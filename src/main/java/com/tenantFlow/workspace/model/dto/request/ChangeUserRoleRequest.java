package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChangeUserRoleRequest(

        @NotNull(message = "Role is required")
        UUID roleId

) {}