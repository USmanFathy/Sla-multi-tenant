package com.tenantFlow.workspace.model.projection;

import java.util.UUID;

public record DepartmentManagerRow(

        UUID departmentId,

        UUID userId,

        String name

) {}