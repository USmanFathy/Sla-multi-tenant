package com.tenantFlow.workspace.model.projection;

import java.util.UUID;

public record TeamHierarchyRow(

        UUID id,

        UUID departmentId,

        String name,

        boolean active

) {}