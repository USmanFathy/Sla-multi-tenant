package com.tenantFlow.workspace.model.dto.response;

import java.util.List;
import java.util.UUID;

public record AuthUserResponse(

        UUID id,
        String name,
        String username,
        String email,
        String avatarUrl,
        String role,
        List<String> permissions

) {
}