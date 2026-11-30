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
    }

    @Override
    public boolean isValid(
            Object object,
            ConstraintValidatorContext context
    ) {

        if (object == null) {
            return true;
        }

        Object value = object;

        UUID ignoreId = null;

        boolean update = !rule.ignoreId().isBlank();

        if (update) {

            DirectFieldAccessor accessor =
                    new DirectFieldAccessor(object);

            value = accessor.getPropertyValue(
                    rule.field()
            );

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

        if (!unique && update) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            rule.message()
                    )
                    .addPropertyNode(rule.field())
                    .addConstraintViolation();
        }

        return unique;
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