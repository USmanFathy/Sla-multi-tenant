package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.dto.RegistrationVerificationDelivery;
import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import com.tenantFlow.workspace.repository.RegistrationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrationVerificationService {

    private final RegistrationRepository registrationRepository;

    private final PasswordTokenService passwordTokenService;

    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom =
            new SecureRandom();


    public String generateToken(
            UserRegistrationRequest registration
    ) {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        registration.setVerificationTokenHash(
                passwordTokenService.hashToken(rawToken)
        );

        registration.setVerificationExpiresAt(
                now.plusHours(24)
        );

        registration.setVerificationSentAt(now);

        return rawToken;
    }

    @Transactional("tenantTransactionManager")
    public RegistrationVerificationDelivery resendVerification(
            UUID registrationId
    ) {

        UserRegistrationRequest registration =
                registrationRepository
                        .findOneById(registrationId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Registration not found"
                                )
                        );

        if (registration.getStatus()
                != RegistrationStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration is not pending"
            );
        }

        if (registration.getEmailVerifiedAt() != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already verified"
            );
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        LocalDateTime lastSentAt =
                registration.getVerificationSentAt();

        if (lastSentAt != null
                && lastSentAt.plusMinutes(1).isAfter(now)) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait before resending verification"
            );
        }

        String rawToken = generateToken(registration);

        return new RegistrationVerificationDelivery(
                registration.getEmail(),
                rawToken
        );
    }
    @Transactional("tenantTransactionManager")
    public void verify(
            String rawToken,
            String password
    ) {

        String hash =
                passwordTokenService.hashToken(rawToken);

        UserRegistrationRequest registration =
                registrationRepository
                        .findOneByVerificationTokenHash(hash)
                        .orElseThrow(this::invalidToken);

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        if (registration.getStatus()
                != RegistrationStatus.PENDING

                || registration.getEmailVerifiedAt() != null

                || registration.getVerificationExpiresAt() == null

                || !registration.getVerificationExpiresAt()
                .isAfter(now)

                || registration.getPasswordHash() == null) {

            throw invalidToken();
        }

        if (!passwordEncoder.matches(
                password,
                registration.getPasswordHash()
        )) {
            throw invalidToken();
        }

        registration.setEmailVerifiedAt(now);

        registration.setVerificationTokenHash(null);

        registration.setVerificationExpiresAt(null);
    }


    private ResponseStatusException invalidToken() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid verification credentials"
        );
    }
}