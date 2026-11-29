package com.tenantFlow.workspace.service;

import com.tenantFlow.mail.MailService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ForgotPasswordService {

    private final PasswordTokenService passwordTokenService;

    private final TenantRepository tenantRepository;

    private final MailService mailService;

    @Value("${app.frontend.password-url}")
    private String passwordUrl;


    public void forgotPassword(String email) {

        UUID tenantId = TenantContext.getTenantId();

        if (tenantId == null ||
                TenantContext.get() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }

        String slug = tenantRepository.findById(tenantId)
                .orElseThrow()
                .getSlug();

        passwordTokenService
                .generateResetToken(email)
                .ifPresent(delivery -> {

                    String resetLink = passwordUrl
                            .replace("{slug}", slug)
                            + "?token=" + delivery.token();

                    try {

                        mailService.send(
                                delivery.email(),
                                "Reset your password",
                                """
                                Hello,

                                You requested a password reset.

                                Reset your password:

                                %s

                                This link expires in 30 minutes.

                                If you did not request this,
                                ignore this email.
                                """.formatted(resetLink)
                        );

                    } catch (MailException e) {

                        log.warn(
                                "Password reset email failed for tenant {}",
                                tenantId
                        );
                    }
                });
    }
}