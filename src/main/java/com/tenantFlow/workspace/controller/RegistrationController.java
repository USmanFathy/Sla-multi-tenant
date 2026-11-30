package com.tenantFlow.workspace.controller;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.dto.RegistrationVerificationDelivery;
import com.tenantFlow.workspace.model.dto.request.UpdateRegistrationStatusRequest;
import com.tenantFlow.workspace.model.dto.response.RegistrationResponse;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import com.tenantFlow.workspace.service.RegistrationMailService;
import com.tenantFlow.workspace.service.RegistrationManagementService;
import com.tenantFlow.workspace.service.RegistrationVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/registration-requests")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class RegistrationController {

    private final RegistrationManagementService
            registrationManagementService;
    private final RegistrationMailService registrationMailService;
    private final RegistrationVerificationService
            registrationVerificationService;
    @PatchMapping("/{id}/status")
    @PreAuthorize("""
    hasAuthority('registrations.approve')
    or hasAuthority('registrations.reject')
""")
    public RegistrationResponse updateStatus(

            @PathVariable UUID id,

            @Valid @RequestBody
            UpdateRegistrationStatusRequest request,

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        Set<String> actorPermissions =
                user.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet());

        RegistrationResponse response =
                registrationManagementService.updateStatus(
                        id,
                        request,
                        user.getId(),
                        actorPermissions
                );

        registrationMailService.sendReviewResult(response);

        return response;
    }
    @PostMapping("/{id}/resend-verification")
    @PreAuthorize("hasAuthority('registrations.approve')")
    public ResponseEntity<Void> resendVerification(
            @PathVariable UUID id
    ) {

        RegistrationVerificationDelivery delivery =
                registrationVerificationService
                        .resendVerification(id);

        registrationMailService.sendVerification(delivery);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('registrations.view')")
    public PaginationResponse<RegistrationResponse> index(

            @RequestParam(required = false)
            RegistrationStatus status,

            @RequestParam(required = false)
            Boolean verified,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size

    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(

                page,

                size,

                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );

        return registrationManagementService.getAll(
                status,
                verified,
                search,
                pageable
        );
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('registrations.view')")
    public RegistrationResponse show(
            @PathVariable UUID id
    ) {

        return registrationManagementService.getById(id);
    }
}