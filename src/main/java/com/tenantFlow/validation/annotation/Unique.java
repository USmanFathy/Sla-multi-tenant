package com.tenantFlow.validation.annotation;

import com.tenantFlow.validation.validator.UniqueValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = UniqueValidator.class)
@Target({
        ElementType.FIELD,
        ElementType.TYPE
})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Unique.List.class)
public @interface Unique {

    Class<?> entity();
    String scopeField() default "";

    String scopeValue() default "";
    String field();

    String ignoreId() default "";

    Database database() default Database.CENTRAL;

    String message() default "Value already exists";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    enum Database {
        CENTRAL,
        TENANT
    }

    @Documented
    @Target({
            ElementType.FIELD,
            ElementType.TYPE
    })
    @Retention(RetentionPolicy.RUNTIME)
    @interface List {
        Unique[] value();
    }
}