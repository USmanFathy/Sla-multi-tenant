package com.tenantFlow.validation.validator;

import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.validation.annotation.UniqueRegistration;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import com.tenantFlow.workspace.repository.UserRepository;
import com.tenantFlow.workspace.repository.RegistrationRepository;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UniqueRegistrationValidator
        implements ConstraintValidator<UniqueRegistration, String> {

    private final UserRepository userRepository;

    private final RegistrationRepository registrationRepository;

    private String field;

    @Override
    public void initialize(UniqueRegistration annotation) {

        this.field = annotation.field();
    }

    @Override
    public boolean isValid(
            String value,
            ConstraintValidatorContext context
    ) {

        if (value == null || value.isBlank()) {
            return true;
        }

        if (TenantContext.get() == null) {
            return true;
        }

        return switch (field) {

            case "username" ->
                    !userRepository.existsByUsername(value)
                            && !registrationRepository
                            .existsByUsernameAndStatus(
                                    value,
                                    RegistrationStatus.PENDING
                            );

            case "email" ->
                    !userRepository.existsByEmail(value)
                            && !registrationRepository
                            .existsByEmailAndStatus(
                                    value,
                                    RegistrationStatus.PENDING
                            );

            default -> throw new IllegalArgumentException(
                    "Unsupported unique field: " + field
            );
        };
    }
}