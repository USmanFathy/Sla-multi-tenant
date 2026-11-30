package com.tenantFlow.workspace.controller;

import com.tenantFlow.security.jwt.RefreshTokenService;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.workspace.model.dto.request.*;
import com.tenantFlow.workspace.model.dto.response.AuthUserResponse;
import com.tenantFlow.workspace.model.dto.response.LoginResponse;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.mapper.AuthUserMapper;
import com.tenantFlow.workspace.service.*;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class AuthController {
    private final ForgotPasswordService forgotPasswordService;
    private final PasswordResetService passwordResetService;
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final AuthUserMapper authUserMapper;
    private final RegistrationService registrationService;
    private final RegistrationMailService registrationMailService;
    private final ProfileService profileService;
    private final RegistrationVerificationService
            registrationVerificationService;
    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, String>> register(

            @Valid @ModelAttribute RegisterRequest request

    ) {

        if (TenantContext.get() == null
                || TenantContext.getTenantId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }

        var delivery = registrationService.register(request);

        registrationMailService.sendVerification(delivery);

        return ResponseEntity.accepted().body(

                Map.of(
                        "message",
                        "Your registration request has been received for processing."
                )
        );
    }
    @PatchMapping("/me")
    public UserResponse updateProfile(

            @AuthenticationPrincipal TenantUserDetails user,

            @Valid @RequestBody UpdateProfileRequest request

    ) {

        return profileService.updateProfile(
                user.getId(),
                request
        );
    }
    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {

        if (TenantContext.getTenantId() == null
                || TenantContext.get() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace is required"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid verification credentials"
            );
        }

        registrationVerificationService.verify(
                request.token(),
                request.password()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Email verified. Waiting for admin approval."
                )
        );
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {

        forgotPasswordService.forgotPassword(
                request.email()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "If the account exists, a password reset link will be sent."
                )
        );
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        refreshTokenService.revoke(
                request.refreshToken()
        );

        return ResponseEntity.noContent().build();
    }
    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(
            @AuthenticationPrincipal TenantUserDetails user
    ) {

        return ResponseEntity.ok(
                authUserMapper.toResponse(user)
        );
    }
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
    @PatchMapping(
            value = "/me/avatar",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public UserResponse updateAvatar(

            @AuthenticationPrincipal TenantUserDetails user,

            @RequestParam("avatar") MultipartFile avatar

    ) {

        return profileService.updateAvatar(
                user.getId(),
                avatar
        );
    }
    @DeleteMapping("/me/avatar")
    public ResponseEntity<Void> deleteAvatar(

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        profileService.deleteAvatar(
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(

            @AuthenticationPrincipal TenantUserDetails user,

            @Valid @RequestBody ChangePasswordRequest request

    ) {

        profileService.changePassword(
                user.getId(),
                request
        );

        return ResponseEntity.noContent().build();
    }
}