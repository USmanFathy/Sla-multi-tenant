package com.tenantFlow.common.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateActiveStatusRequest(

        @NotNull
        Boolean active

) {}