package com.tenantFlow.validation.annotation;

import com.tenantFlow.validation.validator.UniqueRegistrationValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueRegistrationValidator.class)
@Documented
public @interface UniqueRegistration {

    String message() default "Value already exists";

    String field();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}