package com.tenantFlow.workspace.model.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record DepartmentResponse(

        UUID id,

        String name,

        String description,

        boolean active,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}