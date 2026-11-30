package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.validation.annotation.UniqueRegistration;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$")
    @UniqueRegistration(
            field = "username",
            message = "Username already exists"
    )
    private String username;

    @NotBlank
    @Email
    @Size(max = 254)
    @UniqueRegistration(
            field = "email",
            message = "Email already exists"
    )
    private String email;

    @NotBlank
    @Pattern(
            regexp = "^\\+[1-9][0-9]{7,14}$",
            message = "Invalid international phone number"
    )
    private String phone;

    @NotBlank
    @Size(min = 12, max = 64)
    private String password;

    @NotBlank
    private String passwordConfirmation;

    private MultipartFile avatar;

    @AssertTrue(
            message = "Password confirmation does not match"
    )
    public boolean isPasswordConfirmed() {

        return Objects.equals(
                password,
                passwordConfirmation
        );
    }
}