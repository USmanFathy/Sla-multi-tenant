package com.tenantFlow.workspace.model.dto.response;

import java.util.UUID;

public record TeamHierarchyResponse(

        UUID id,

        String name,

        boolean active,

        boolean available,

        long memberCount,

        long leaderCount,

        long totalMembers

) {}