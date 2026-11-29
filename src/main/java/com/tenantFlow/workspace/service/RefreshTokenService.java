package com.tenantFlow.security.jwt;

import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.entity.RefreshToken;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.model.dto.response.LoginResponse;
import com.tenantFlow.workspace.model.mapper.AuthUserMapper;
import com.tenantFlow.workspace.repository.RefreshTokenRepository;
import com.tenantFlow.workspace.repository.UserRepository;
import com.tenantFlow.workspace.service.PasswordTokenService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final UserRepository userRepository;

    private final PasswordTokenService passwordTokenService;

    private final JwtService jwtService;

    private final AuthUserMapper authUserMapper;

    private final SecureRandom secureRandom =
            new SecureRandom();

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;


    @Transactional("tenantTransactionManager")
    public String generateRefreshToken(UUID userId) {

        requireTenant();

        User user = userRepository.findOneById(userId)
                .orElseThrow(this::invalidToken);

        validateUser(user);

        return issueToken(user);
    }


    @Transactional("tenantTransactionManager")
    public LoginResponse refresh(String rawToken) {

        requireTenant();

        String tokenHash =
                passwordTokenService.hashToken(rawToken);

        UUID userId = refreshTokenRepository
                .findUserIdByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        // Lock user first
        User user = userRepository.findOneById(userId)
                .orElseThrow(this::invalidToken);

        // Then lock refresh token
        RefreshToken oldToken = refreshTokenRepository
                .findOneByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        if (oldToken.getRevokedAt() != null ||
                !oldToken.getExpiresAt().isAfter(now)) {

            throw invalidToken();
        }

        validateUser(user);

        // Revoke old token
        oldToken.setRevokedAt(now);

        // Generate new refresh token
        String newRefreshToken = issueToken(user);

        // Generate new access token
        String newAccessToken =
                jwtService.generateAccessToken(
                        user.getId(),
                        TenantContext.getTenantId()
                );

        return new LoginResponse(

                newAccessToken,

                newRefreshToken,

                "Bearer",

                jwtService.getAccessTokenExpiration(),

                authUserMapper.toResponse(
                        new TenantUserDetails(user)
                )
        );
    }

    @Transactional("tenantTransactionManager")
    public void revoke(String rawToken) {

        requireTenant();

        String tokenHash =
                passwordTokenService.hashToken(rawToken);

        UUID userId = refreshTokenRepository
                .findUserIdByTokenHash(tokenHash)
                .orElse(null);

        if (userId == null) {
            return;
        }

        if (userRepository.findOneById(userId).isEmpty()) {
            return;
        }

        refreshTokenRepository
                .findOneByTokenHash(tokenHash)
                .ifPresent(token -> {

                    if (token.getRevokedAt() == null) {

                        token.setRevokedAt(
                                LocalDateTime.now(ZoneOffset.UTC)
                        );
                    }
                });
    }
    private String issueToken(User user) {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        RefreshToken token = new RefreshToken();

        token.setUser(user);

        token.setTokenHash(
                passwordTokenService.hashToken(rawToken)
        );

        token.setCreatedAt(now);

        token.setExpiresAt(
                now.plusSeconds(refreshTokenExpiration)
        );

        refreshTokenRepository.save(token);

        return rawToken;
    }


    private void validateUser(User user) {

        if (user.getStatus() != UserStatus.ACTIVE ||
                user.getPassword() == null) {

            throw invalidToken();
        }
    }


    private void requireTenant() {

        if (TenantContext.get() == null ||
                TenantContext.getTenantId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }
    }


    private ResponseStatusException invalidToken() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid or expired refresh token"
        );
    }
}