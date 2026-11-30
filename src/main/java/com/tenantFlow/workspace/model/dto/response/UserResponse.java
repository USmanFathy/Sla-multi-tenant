package com.tenantFlow.workspace.model.dto.response;

import com.tenantFlow.workspace.model.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(

        UUID id,

        String name,

        String username,

        String email,

        String phone,

        String avatarUrl,

        UserStatus status,

        UUID roleId,

        String role,

        LocalDateTime createdAt,

        LocalDateTime updatedAt,
        String suspensionReason,

        LocalDateTime lastSuspendedAt,

        UUID suspendedBy
) {}