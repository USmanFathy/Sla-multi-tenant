package com.tenantFlow.workspace.model.dto.response;

import com.tenantFlow.common.dto.LookupResponse;

import java.util.List;
import java.util.UUID;

public record DepartmentHierarchyResponse(

        UUID id,

        String name,

        boolean active,

        List<LookupResponse> managers,

        List<TeamHierarchyResponse> teams

) {}