package com.tenantFlow.workspace.service;

import com.tenantFlow.mail.MailService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.tenant.repository.TenantRepository;
import com.tenantFlow.workspace.model.dto.RegistrationVerificationDelivery;
import com.tenantFlow.workspace.model.dto.response.RegistrationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationMailService {

    private final MailService mailService;

    private final TenantRepository tenantRepository;

    @Value("${app.frontend.verification-url}")
    private String verificationUrl;

    public void sendReviewResult(
            RegistrationResponse registration
    ) {

        String subject = switch (registration.status()) {

            case APPROVED -> "Registration approved";

            case REJECTED -> "Registration rejected";

            default -> throw new IllegalArgumentException(
                    "Invalid registration status"
            );
        };

        String body = switch (registration.status()) {

            case APPROVED -> """
                Hello %s,

                Your registration has been approved.

                You can now log in to your workspace
                using your username and password.

                Welcome to TenantFlow.
                """.formatted(registration.name());

            case REJECTED -> """
                Hello %s,

                Your registration has been rejected.

                Reason: %s

                Please contact your workspace administrator
                for more information.
                """.formatted(
                    registration.name(),
                    registration.rejectionReason()
            );

            default -> throw new IllegalArgumentException(
                    "Invalid registration status"
            );
        };

        try {

            mailService.send(
                    registration.email(),
                    subject,
                    body
            );

        } catch (MailException e) {

            log.warn(
                    "Failed to send registration result for request {}",
                    registration.id()
            );
        }
    }
    public void sendVerification(
            RegistrationVerificationDelivery delivery
    ) {

        String slug = tenantRepository
                .findById(TenantContext.getTenantId())
                .orElseThrow()
                .getSlug();

        String link = verificationUrl
                .replace("{slug}", slug)
                + "?token=" + delivery.token();

        try {

            mailService.send(
                    delivery.email(),
                    "Verify your email",
                    """
                    Welcome to TenantFlow.

                    Please verify your email address:

                    %s

                    This link expires in 24 hours.

                    If you did not register,
                    ignore this email.
                    """.formatted(link)
            );

        } catch (MailException e) {

            log.warn(
                    "Registration verification email failed"
            );
        }
    }
}