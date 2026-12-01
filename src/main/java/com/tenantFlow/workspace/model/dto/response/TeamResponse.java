package com.tenantFlow.workspace.model.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record TeamResponse(

        UUID id,

        String name,

        String description,

        UUID departmentId,

        String departmentName,

        boolean active,

        boolean departmentActive,

        boolean available,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}