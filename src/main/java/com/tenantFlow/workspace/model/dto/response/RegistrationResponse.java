package com.tenantFlow.workspace.model.dto.response;

import com.tenantFlow.workspace.model.enums.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record RegistrationResponse(

        UUID id,

        String name,

        String username,

        String email,

        String phone,

        String avatarUrl,
        RegistrationStatus status,

        LocalDateTime emailVerifiedAt,

        String rejectionReason,

        UUID reviewedById,

        LocalDateTime reviewedAt,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}