package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.*;
import java.util.Objects;

public record ChangePasswordRequest(

        @NotBlank
        @Size(max = 64)
        String currentPassword,

        @NotBlank
        @Size(min = 8, max = 64)
        String newPassword,

        @NotBlank
        @Size(max = 64)
        String passwordConfirmation

) {

    @AssertTrue(message = "Password confirmation does not match")
    public boolean isPasswordConfirmed() {

        return Objects.equals(
                newPassword,
                passwordConfirmation
        );
    }

    @Override
    public String toString() {
        return "ChangePasswordRequest[REDACTED]";
    }
}