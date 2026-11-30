package com.tenantFlow.workspace.model.dto;

public record RegistrationVerificationDelivery(

        String email,
        String token

) {

    @Override
    public String toString() {
        return "RegistrationVerificationDelivery[REDACTED]";
    }
}