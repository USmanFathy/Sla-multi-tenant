package com.tenantFlow.tenant.service;

import com.tenantFlow.mail.MailService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.tenant.model.entity.Tenant;
import com.tenantFlow.tenant.model.entity.TenantOwnerRegistration;
import com.tenantFlow.tenant.model.enums.TenantStatus;
import com.tenantFlow.tenant.repository.TenantOwnerRegistrationRepository;
import com.tenantFlow.tenant.repository.TenantRepository;
import com.tenantFlow.workspace.model.dto.request.OwnerSeedData;
import com.tenantFlow.workspace.seeder.TenantOwnerSeeder;
import com.tenantFlow.workspace.service.PasswordTokenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantProvisioningService {

    private final DataSource dataSource;

    private final TenantRepository tenantRepository;

    private final TenantMigrationService migrationService;

    private final TenantOwnerSeeder tenantOwnerSeeder;

    private final TenantOwnerRegistrationRepository
            tenantOwnerRegistrationRepository;

    private final TenantActivationService
            tenantActivationService;

    private final TenantProvisioningFailureService
            failureService;

    private final PasswordTokenService passwordTokenService;

    private final MailService mailService;

    @Value("${app.frontend.password-url}")
    private String passwordUrl;


    public void provisionTenant(UUID tenantId) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Tenant not found"
                        )
                );

        if (tenant.getStatus() != TenantStatus.PROVISIONING) {
            return;
        }

        String databaseName = tenant.getDatabaseName();

        String token;
        String ownerEmail;

        try {

            // 1. Create tenant database

            createDatabase(databaseName);


            // 2. Execute Flyway migrations

            migrationService.migrate(databaseName);


            // 3. Retrieve owner registration

            TenantOwnerRegistration registration =
                    tenantOwnerRegistrationRepository
                            .findByTenant_Id(tenantId)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Owner registration not found"
                                    )
                            );


            // 4. Prepare owner data

            OwnerSeedData ownerData = new OwnerSeedData(
                    registration.getId(),
                    registration.getName(),
                    registration.getUsername(),
                    registration.getEmail()
            );

            ownerEmail = ownerData.email();


            // 5. Initialize tenant context

            TenantContext.set(databaseName);

            try {

                // 6. Create owner account

                tenantOwnerSeeder.seed(ownerData);


                // 7. Generate password setup token

                token = passwordTokenService
                        .generateOwnerSetupToken(
                                ownerData.registrationId()
                        );

            } finally {

                TenantContext.clear();
            }


            // 8. Activate tenant and branding

            tenantActivationService.activate(tenantId);

            log.info(
                    "Tenant activated successfully: {}",
                    tenantId
            );

        } catch (RuntimeException e) {

            log.error(
                    "Tenant provisioning failed: {}",
                    tenantId,
                    e
            );

            try {

                failureService.markFailed(tenantId);

            } catch (RuntimeException statusException) {

                e.addSuppressed(statusException);

                log.error(
                        "Failed to update tenant status: {}",
                        tenantId,
                        statusException
                );
            }

            throw e;
        }


        // 9. Send password setup email

        sendOwnerInvitation(
                tenantId,
                tenant.getSlug(),
                ownerEmail,
                token
        );
    }


    private void sendOwnerInvitation(
            UUID tenantId,
            String slug,
            String email,
            String token
    ) {

        String link = passwordUrl.replace(
                "{slug}",
                slug
        ) + "?token=" + token;

        try {

            mailService.send(
                    email,
                    "Welcome to TenantFlow",
                    """
                    Welcome to TenantFlow!

                    Your workspace has been successfully activated.

                    Please set your password using the link below:

                    %s

                    This link expires in 24 hours.

                    Best regards,
                    TenantFlow Team
                    """.formatted(link)
            );

            log.info(
                    "Owner invitation sent for tenant: {}",
                    tenantId
            );

        } catch (MailException e) {

            log.error(
                    "Owner invitation delivery failed for tenant: {}",
                    tenantId
            );
        }
    }


    public void createDatabase(String databaseName) {

        validateDatabaseName(databaseName);

        String sql = "CREATE DATABASE IF NOT EXISTS `"
                + databaseName + "`";

        try (
                Connection connection =
                        dataSource.getConnection();

                Statement statement =
                        connection.createStatement()
        ) {

            statement.execute(sql);

            log.info(
                    "Tenant database prepared: {}",
                    databaseName
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Failed to create tenant database",
                    e
            );
        }
    }


    private void validateDatabaseName(String databaseName) {

        if (databaseName == null ||
                !databaseName.matches("^[a-zA-Z0-9_]{1,64}$")) {

            throw new IllegalArgumentException(
                    "Invalid database name"
            );
        }
    }
}