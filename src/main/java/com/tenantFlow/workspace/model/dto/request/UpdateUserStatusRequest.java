package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.workspace.model.enums.UserStatus;
import jakarta.validation.constraints.*;

public record UpdateUserStatusRequest(

        @NotNull
        UserStatus status,

        @Size(max = 255)
        String reason

) {

    @AssertTrue(message = "Invalid status or suspension reason")
    public boolean isValidStatusData() {

        if (status == null) {
            return true;
        }

        return switch (status) {

            case SUSPENDED ->
                    reason != null && !reason.isBlank();

            case ACTIVE ->
                    reason == null;

            default -> false;
        };
    }
}