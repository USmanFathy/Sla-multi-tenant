package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.*;
import java.util.Set;

public record CreateRoleRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 255)
        String description,

        @NotNull
        @Size(max = 100)
        Set<@NotBlank @Size(max = 100) String> permissions

) {}