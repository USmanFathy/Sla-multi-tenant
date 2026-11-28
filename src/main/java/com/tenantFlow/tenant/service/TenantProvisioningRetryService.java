package com.tenantFlow.tenant.service;

import com.tenantFlow.tenant.event.TenantApprovedEvent;
import com.tenantFlow.tenant.model.entity.Tenant;
import com.tenantFlow.tenant.model.enums.TenantStatus;
import com.tenantFlow.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantProvisioningRetryService {

    private final TenantRepository tenantRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional("transactionManager")
    public void retry(UUID tenantId) {

        Tenant tenant = tenantRepository
                .findByIdForUpdate(tenantId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Tenant not found"
                        )
                );

        if (tenant.getStatus() !=
                TenantStatus.PROVISIONING_FAILED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tenant is not eligible for retry"
            );
        }

        tenant.setStatus(TenantStatus.PROVISIONING);

        eventPublisher.publishEvent(
                new TenantApprovedEvent(tenantId)
        );
    }
}