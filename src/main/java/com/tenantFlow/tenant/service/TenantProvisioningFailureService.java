package com.tenantFlow.tenant.service;

import com.tenantFlow.tenant.model.entity.Tenant;
import com.tenantFlow.tenant.model.enums.TenantStatus;
import com.tenantFlow.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantProvisioningFailureService {

    private final TenantRepository tenantRepository;

    @Transactional("transactionManager")
    public void markFailed(UUID tenantId) {

        Tenant tenant = tenantRepository
                .findByIdForUpdate(tenantId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Tenant not found"
                        )
                );

        if (tenant.getStatus() != TenantStatus.PROVISIONING) {
            return;
        }

        tenant.setStatus(TenantStatus.PROVISIONING_FAILED);
    }
}