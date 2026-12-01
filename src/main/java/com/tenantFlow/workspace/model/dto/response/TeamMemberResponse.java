package com.tenantFlow.workspace.model.dto.response;

import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record TeamMemberResponse(

        UUID userId,

        String name,

        String username,

        TeamMembershipRole membershipRole,

        LocalDateTime joinedAt,

        UUID addedBy

) {}