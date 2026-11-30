package com.tenantFlow.workspace.model.dto.request;

import jakarta.validation.constraints.*;

public record UpdateProfileRequest(

        @Size(min = 1, max = 100)
        @Pattern(
                regexp = ".*\\S.*",
                message = "Name cannot be blank"
        )
        String name,

        @Size(min = 3, max = 50)
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "Invalid username"
        )
        String username,

        @Pattern(
                regexp = "^\\+[1-9][0-9]{7,14}$",
                message = "Invalid phone number"
        )
        String phone

) {}