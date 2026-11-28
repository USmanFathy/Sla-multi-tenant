package com.tenantFlow.security.jwt;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenExpiration;


    public String generateAccessToken(
            UUID userId,
            UUID tenantId
    ) {

        if (userId == null || tenantId == null) {
            throw new IllegalArgumentException(
                    "User and tenant IDs are required"
            );
        }

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(userId.toString())

                .audience(List.of("tenantflow-api"))

                .issuedAt(now)

                .expiresAt(
                        now.plusSeconds(accessTokenExpiration)
                )

                .id(UUID.randomUUID().toString())

                .claim("tenant_id", tenantId.toString())

                .claim("token_use", "access")

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }
}