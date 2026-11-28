package com.tenantFlow.tenant.service;

import com.tenantFlow.storage.StorageService;
import com.tenantFlow.tenant.model.dto.response.TenantResolveResponse;
import com.tenantFlow.tenant.model.entity.Tenant;
import com.tenantFlow.tenant.model.enums.BrandingStatus;
import com.tenantFlow.tenant.model.enums.TenantStatus;
import com.tenantFlow.tenant.repository.TenantBrandingRepository;
import com.tenantFlow.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TenantResolveService {

    private final TenantRepository tenantRepository;

    private final TenantBrandingRepository
            tenantBrandingRepository;

    private final StorageService storageService;


    @Transactional(
            value = "transactionManager",
            readOnly = true
    )
    public TenantResolveResponse resolve(String code) {

        Tenant tenant = tenantRepository
                .findByCode(code)
                .filter(t -> t.getStatus() == TenantStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Workspace not found"
                        )
                );

        TenantResolveResponse.Branding branding =
                tenantBrandingRepository
                        .findFirstByTenant_IdAndStatusOrderByVersionDesc(
                                tenant.getId(),
                                BrandingStatus.ACTIVE
                        )
                        .map(b -> new TenantResolveResponse.Branding(
                                resolveUrl(b.getLogoKey()),
                                resolveUrl(b.getFaviconKey()),
                                b.getPrimaryColor(),
                                b.getSecondaryColor()
                        ))
                        .orElse(null);

        return new TenantResolveResponse(
                tenant.getName(),
                tenant.getSlug(),
                tenant.getSlug(),
                branding
        );
    }

    private String resolveUrl(String key) {

        return key == null
                ? null
                : storageService.getUrl(key);
    }
}