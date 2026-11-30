package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.*;

public record VerifyEmailRequest(

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_-]{43}$")
        String token,

        @NotBlank
        @Size(max = 64)
        String password

) {

    @Override
    public String toString() {
        return "VerifyEmailRequest[REDACTED]";
    }
}