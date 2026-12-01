package com.tenantFlow.validation.validator;

import com.tenantFlow.validation.annotation.Unique;
import com.tenantFlow.tenant.context.TenantContext;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.springframework.beans.DirectFieldAccessor;

import java.util.UUID;

public class UniqueValidator
        implements ConstraintValidator<Unique, Object> {

    @PersistenceContext(unitName = "central")
    private EntityManager centralEntityManager;

    @PersistenceContext(unitName = "tenant")
    private EntityManager tenantEntityManager;

    private Unique rule;

    @Override
    public void initialize(Unique annotation) {

        this.rule = annotation;

        if (rule.scopeField().isBlank()
                != rule.scopeValue().isBlank()) {

            throw new IllegalArgumentException(
                    "Both scopeField and scopeValue are required"
            );
        }
    }

    @Override
    public boolean isValid(
            Object object,
            ConstraintValidatorContext context
    ) {

        if (object == null) {
            return true;
        }

        boolean scoped =
                !rule.scopeField().isBlank();

        boolean update =
                !rule.ignoreId().isBlank();

        boolean classLevel = scoped || update;

        Object value = object;

        Object scopeValue = null;

        UUID ignoreId = null;

        if (classLevel) {

            DirectFieldAccessor accessor =
                    new DirectFieldAccessor(object);

            value = accessor.getPropertyValue(
                    rule.field()
            );

            if (update) {

                Object id = accessor.getPropertyValue(
                        rule.ignoreId()
                );

                if (!(id instanceof UUID uuid)) {

                    throw new IllegalStateException(
                            "Valid UUID is required"
                    );
                }

                ignoreId = uuid;
            }

            if (scoped) {

                scopeValue = accessor.getPropertyValue(
                        rule.scopeValue()
                );

                if (scopeValue == null) {

                    if (update) {
                        throw new IllegalStateException(
                                "Trusted scope is required"
                        );
                    }

                    return true;
                }
            }
        }

        if (value == null) {
            return true;
        }

        if (value instanceof String text
                && text.isBlank()) {

            return true;
        }

        EntityManager entityManager =
                resolveEntityManager();

        CriteriaBuilder cb =
                entityManager.getCriteriaBuilder();

        CriteriaQuery<Integer> query =
                cb.createQuery(Integer.class);

        Root<?> root =
                query.from(rule.entity());

        Predicate predicate = cb.equal(
                root.get(rule.field()),
                value
        );

        if (scoped) {

            predicate = cb.and(
                    predicate,
                    cb.equal(
                            resolvePath(
                                    root,
                                    rule.scopeField()
                            ),
                            scopeValue
                    )
            );
        }

        if (ignoreId != null) {

            predicate = cb.and(
                    predicate,
                    cb.notEqual(
                            root.get("id"),
                            ignoreId
                    )
            );
        }

        query.select(cb.literal(1));

        query.where(predicate);

        boolean unique = entityManager
                .createQuery(query)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();

        if (!unique && classLevel) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            rule.message()
                    )
                    .addPropertyNode(rule.field())
                    .addConstraintViolation();
        }

        return unique;
    }

    private Path<?> resolvePath(
            Root<?> root,
            String field
    ) {

        Path<?> path = root;

        for (String part : field.split("\\.")) {

            path = path.get(part);
        }

        return path;
    }

    private EntityManager resolveEntityManager() {

        if (rule.database() == Unique.Database.TENANT) {

            if (TenantContext.getTenantId() == null) {

                throw new IllegalStateException(
                        "Tenant context is required"
                );
            }

            return tenantEntityManager;
        }

        return centralEntityManager;
    }
}