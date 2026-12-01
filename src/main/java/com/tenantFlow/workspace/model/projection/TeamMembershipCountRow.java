package com.tenantFlow.workspace.model.projection;

import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import java.util.UUID;

public record TeamMembershipCountRow(

        UUID teamId,

        TeamMembershipRole role,

        Long total

) {}