package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import jakarta.validation.constraints.NotNull;

public record UpdateTeamMemberRoleRequest(

        @NotNull
        TeamMembershipRole membershipRole

) {}