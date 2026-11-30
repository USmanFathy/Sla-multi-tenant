package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateDepartmentStatusRequest(

        @NotNull
        Boolean active

) {}