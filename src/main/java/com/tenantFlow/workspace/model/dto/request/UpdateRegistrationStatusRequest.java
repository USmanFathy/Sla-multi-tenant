package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record UpdateRegistrationStatusRequest(

        @NotNull
        RegistrationStatus status,

        UUID roleId,

        @Size(max = 255)
        String reason

) {

    @AssertTrue(
            message = "Approved requires roleId and rejected requires reason"
    )
    public boolean isValidStatusData() {

        if (status == null) {
            return true;
        }

        return switch (status) {

            case APPROVED ->
                    roleId != null && reason == null;

            case REJECTED ->
                    roleId == null
                            && reason != null
                            && !reason.isBlank();

            case PENDING -> false;
        };
    }
}