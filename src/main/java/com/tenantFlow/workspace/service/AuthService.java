package com.tenantFlow.workspace.service;

import com.tenantFlow.security.jwt.JwtService;
import com.tenantFlow.security.jwt.RefreshTokenService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.dto.request.LoginRequest;
import com.tenantFlow.workspace.model.dto.response.LoginResponse;
import com.tenantFlow.workspace.model.mapper.AuthUserMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthUserMapper authUserMapper;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    public AuthService(
            @Qualifier("tenantAuthenticationManager")
            AuthenticationManager authenticationManager,
            AuthUserMapper authUserMapper,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.authUserMapper = authUserMapper;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }
    public LoginResponse  login(LoginRequest request) {

        if (TenantContext.get() == null ||
                TenantContext.getTenantId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }
        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        try {

            Authentication authentication =
                    authenticationManager.authenticate(

                            UsernamePasswordAuthenticationToken
                                    .unauthenticated(
                                            request.username(),
                                            request.password()
                                    )
                    );

            TenantUserDetails user =
                    (TenantUserDetails)
                            authentication.getPrincipal();

            String accessToken = jwtService.generateAccessToken(
                    user.getId(),
                    TenantContext.getTenantId()
            );
            String refreshToken =
                    refreshTokenService.generateRefreshToken(
                            user.getId()
                    );

            return new LoginResponse(

                    accessToken,

                    refreshToken,

                    "Bearer",

                    jwtService.getAccessTokenExpiration(),

                    authUserMapper.toResponse(user)
            );

        } catch (BadCredentialsException |
                 AccountStatusException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }
    }
}