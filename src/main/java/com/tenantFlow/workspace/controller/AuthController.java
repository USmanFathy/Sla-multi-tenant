package com.tenantFlow.workspace.controller;

import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.workspace.model.dto.request.ResetPasswordRequest;
import com.tenantFlow.workspace.service.PasswordResetService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final PasswordResetService passwordResetService;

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