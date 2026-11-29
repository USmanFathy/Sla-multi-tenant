package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.dto.request.ResetPasswordRequest;
import com.tenantFlow.workspace.model.entity.PasswordResetToken;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.PasswordTokenPurpose;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.repository.PasswordResetTokenRepository;
import com.tenantFlow.workspace.repository.RefreshTokenRepository;
import com.tenantFlow.workspace.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private final PasswordTokenService passwordTokenService;

    private final PasswordEncoder passwordEncoder;

    @Transactional("tenantTransactionManager")
    public void resetPassword(ResetPasswordRequest request) {

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds the supported byte limit"
            );
        }

        String tokenHash = passwordTokenService
                .hashToken(request.token());

        UUID userId = tokenRepository
                .findUserIdByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        User user = userRepository
                .findOneById(userId)
                .orElseThrow(this::invalidToken);

        PasswordResetToken token = tokenRepository
                .findOneByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        if (token.getUsedAt() != null ||
                !token.getExpiresAt().isAfter(now)) {

            throw invalidToken();
        }

        if (token.getPurpose() ==
                PasswordTokenPurpose.SET_PASSWORD) {

            if (user.getStatus() != UserStatus.INVITED) {

                throw invalidToken();
            }

            user.setStatus(UserStatus.ACTIVE);

        } else if (token.getPurpose() ==
                PasswordTokenPurpose.RESET_PASSWORD) {

            if (user.getStatus() != UserStatus.ACTIVE) {

                throw invalidToken();
            }

        } else {

            throw invalidToken();
        }

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        token.setUsedAt(now);
        refreshTokenRepository.revokeAllByUserId(
                user.getId(),
                now
        );
    }

    private ResponseStatusException invalidToken() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired password token"
        );
    }
}