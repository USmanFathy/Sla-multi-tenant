package com.tenantFlow.tenant.controller;

import com.tenantFlow.tenant.model.dto.request.TenantResolveRequest;
import com.tenantFlow.tenant.model.dto.response.TenantResolveResponse;
import com.tenantFlow.tenant.service.TenantResolveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/tenant")
public class TenantAuthController {

    private final TenantResolveService tenantResolveService;

    @PostMapping("/resolve")
    public ResponseEntity<TenantResolveResponse> resolve(
            @Valid @RequestBody TenantResolveRequest request
    ) {

        return ResponseEntity.ok(
                tenantResolveService.resolve(request.code())
        );
    }
}