package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.*;
import java.util.Objects;

public record ResetPasswordRequest(

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_-]{43}$")
        String token,

        @NotBlank
        @Size(min = 8, max = 64)
        String password,

        @NotBlank
        String passwordConfirmation

) {

    @AssertTrue(message = "Password confirmation does not match")
    public boolean isPasswordConfirmed() {

        return Objects.equals(password, passwordConfirmation);
    }
}