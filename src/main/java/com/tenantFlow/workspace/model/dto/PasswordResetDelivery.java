package com.tenantFlow.workspace.model.dto;

public record PasswordResetDelivery(
        String email,
        String token
) {
    @Override
    public String toString() {
        return "PasswordResetDelivery[REDACTED]";
    }
}