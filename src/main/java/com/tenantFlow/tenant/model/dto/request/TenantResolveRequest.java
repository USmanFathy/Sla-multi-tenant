package com.tenantFlow.tenant.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TenantResolveRequest(

        @NotBlank
        @Pattern(
                regexp = "^[0-9]{6}$",
                message = "Invalid company code"
        )
        String code

) {
}