package com.tenantFlow.workspace.specification;

import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class UserSpecification {

    private UserSpecification() {}

    public static Specification<User> filter(

            UserStatus status,

            UUID roleId,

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

            if (roleId != null) {

                predicates.add(
                        cb.equal(
                                root.get("role").get("id"),
                                roleId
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