package com.tenantFlow.workspace.model.dto.response;

import java.util.List;
import java.util.UUID;

public record RoleResponse(

        UUID id,
        String name,
        String description,
        boolean system,
        List<String> permissions

) {}