package com.tenantFlow.workspace.model.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record DepartmentManagerResponse(

        UUID userId,

        String name,

        String username,

        LocalDateTime assignedAt,

        UUID assignedBy

) {}