package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChangeTeamDepartmentRequest(

        @NotNull
        UUID departmentId

) {}