package com.tenantFlow.security.jwt;

import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.security.service.TenantUserDetailsService;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class TenantJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final TenantUserDetailsService userDetailsService;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        UUID currentTenantId = TenantContext.getTenantId();

        String tokenTenantId =
                jwt.getClaimAsString("tenant_id");

        // Validate tenant before querying its database
        if (currentTenantId == null ||
                !currentTenantId.toString().equals(tokenTenantId)) {

            throw invalidToken();
        }

        UUID userId;

        try {

            userId = UUID.fromString(jwt.getSubject());

        } catch (IllegalArgumentException |
                 NullPointerException e) {

            throw invalidToken();
        }

        TenantUserDetails user;

        try {

            user = userDetailsService.loadUserById(userId);

        } catch (UsernameNotFoundException e) {

            throw invalidToken();
        }

        if (!user.isEnabled()
                || !user.isAccountNonLocked()
                || user.getPassword() == null) {

            throw invalidToken();
        }

        Instant issuedAt = jwt.getIssuedAt();

        LocalDateTime lastSuspendedAt =
                user.getLastSuspendedAt();

        if (issuedAt == null) {

            throw invalidToken();
        }

        if (lastSuspendedAt != null) {

            Instant suspendedAt =
                    lastSuspendedAt.toInstant(ZoneOffset.UTC);

            if (issuedAt.getEpochSecond()
                    <= suspendedAt.getEpochSecond()) {

                throw invalidToken();
            }
        }

        user.eraseCredentials();

        return UsernamePasswordAuthenticationToken
                .authenticated(
                        user,
                        null,
                        user.getAuthorities()
                );
    }

    private InvalidBearerTokenException invalidToken() {

        return new InvalidBearerTokenException(
                "Invalid access token"
        );
    }
}