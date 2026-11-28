package com.tenantFlow.workspace.controller;

import com.tenantFlow.security.jwt.RefreshTokenService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.workspace.model.dto.request.LoginRequest;
import com.tenantFlow.workspace.model.dto.request.RefreshTokenRequest;
import com.tenantFlow.workspace.model.dto.request.ResetPasswordRequest;
import com.tenantFlow.workspace.model.dto.response.LoginResponse;
import com.tenantFlow.workspace.service.AuthService;
import com.tenantFlow.workspace.service.PasswordResetService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class AuthController {

    private final PasswordResetService passwordResetService;
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        return ResponseEntity.ok(
                refreshTokenService.refresh(
                        request.refreshToken()
                )
        );
    }
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

        if (TenantContext.get() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Password updated successfully"
                )
        );
    }
}