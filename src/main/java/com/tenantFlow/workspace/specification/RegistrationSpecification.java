package com.tenantFlow.workspace.specification;

import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RegistrationSpecification {

    private RegistrationSpecification() {
    }

    public static Specification<UserRegistrationRequest> filter(

            RegistrationStatus status,

            Boolean verified,

            String search

    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            if (status != null) {

                predicates.add(
                        cb.equal(
                                root.get("status"),
                                status
                        )
                );
            }

            if (verified != null) {

                predicates.add(

                        verified

                                ? cb.isNotNull(
                                root.get("emailVerifiedAt")
                        )

                                : cb.isNull(
                                root.get("emailVerifiedAt")
                        )
                );
            }

            if (search != null && !search.isBlank()) {

                String pattern = "%"
                        + escapeLike(
                        search.strip()
                                .toLowerCase(Locale.ROOT)
                )
                        + "%";

                predicates.add(

                        cb.or(

                                cb.like(
                                        cb.lower(root.get("name")),
                                        pattern, '!'
                                ),

                                cb.like(
                                        cb.lower(root.get("username")),
                                        pattern, '!'
                                ),

                                cb.like(
                                        cb.lower(root.get("email")),
                                        pattern, '!'
                                ),

                                cb.like(
                                        root.get("phone"),
                                        pattern, '!'
                                )
                        )
                );
            }

            return cb.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }

    private static String escapeLike(String value) {

        return value
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}