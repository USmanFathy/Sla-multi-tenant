package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.entity.PasswordResetToken;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.PasswordTokenPurpose;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.repository.PasswordResetTokenRepository;
import com.tenantFlow.workspace.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import java.util.Optional;
import com.tenantFlow.workspace.model.dto.PasswordResetDelivery;
@Service
@RequiredArgsConstructor
public class PasswordTokenService {

    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final UserRepository userRepository;

    private final SecureRandom secureRandom =
            new SecureRandom();

    @Transactional("tenantTransactionManager")
    public String generateOwnerSetupToken(
            UUID registrationId
    ) {

        User user = userRepository
                .findOneByOwnerRegistrationId(registrationId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Owner not found"
                        )
                );

        if (user.getStatus() != UserStatus.INVITED) {

            throw new IllegalStateException(
                    "Owner is not eligible for password setup"
            );
        }

        String rawToken = generateToken();

        PasswordResetToken token = tokenRepository
                .findByUser_IdAndPurpose(
                        user.getId(),
                        PasswordTokenPurpose.SET_PASSWORD
                )
                .orElseGet(PasswordResetToken::new);

        token.setUser(user);

        token.setTokenHash(hashToken(rawToken));

        token.setPurpose(
                PasswordTokenPurpose.SET_PASSWORD
        );

        token.setExpiresAt(
                LocalDateTime.now(ZoneOffset.UTC)
                        .plusHours(24)
        );

        token.setUsedAt(null);

        tokenRepository.save(token);

        return rawToken;
    }

    private String generateToken() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    public String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Failed to hash token", e
            );
        }
    }
    @Transactional("tenantTransactionManager")
    public Optional<PasswordResetDelivery> generateResetToken(
            String email
    ) {

        User user = userRepository.findOneByEmail(email)
                .orElse(null);

        if (user == null ||
                user.getStatus() != UserStatus.ACTIVE) {

            return Optional.empty();
        }

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        PasswordResetToken token =
                passwordResetTokenRepository
                        .findByUser_IdAndPurpose(
                                user.getId(),
                                PasswordTokenPurpose.RESET_PASSWORD
                        )
                        .orElseGet(PasswordResetToken::new);

        token.setUser(user);

        token.setTokenHash(hashToken(rawToken));

        token.setPurpose(
                PasswordTokenPurpose.RESET_PASSWORD
        );

        token.setExpiresAt(
                LocalDateTime.now(ZoneOffset.UTC)
                        .plusMinutes(30)
        );

        token.setUsedAt(null);

        passwordResetTokenRepository.save(token);

        return Optional.of(
                new PasswordResetDelivery(
                        user.getEmail(),
                        rawToken
                )
        );
    }
}