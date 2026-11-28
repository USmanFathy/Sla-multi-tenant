package com.tenantFlow.workspace.model.dto.response;

public record LoginResponse(

        String accessToken,

        String refreshToken,

        String tokenType,

        long expiresIn,

        AuthUserResponse user

) {
}