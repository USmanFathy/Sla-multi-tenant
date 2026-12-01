package com.tenantFlow.workspace.specification;

import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.model.entity.Department;

import jakarta.persistence.criteria.*;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TeamSpecification {

    public static Specification<Team> filter(
            String search,
            UUID departmentId,
            Boolean active,
            Boolean available
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            if (departmentId != null) {

                predicates.add(
                        cb.equal(
                                root.get("department").get("id"),
                                departmentId
                        )
                );
            }

            if (active != null) {

                predicates.add(
                        cb.equal(root.get("active"), active)
                );
            }

            if (available != null) {

                Join<Team, Department> department =
                        root.join(
                                "department",
                                JoinType.INNER
                        );

                Predicate availability = cb.and(
                        cb.isTrue(root.get("active")),
                        cb.isTrue(department.get("active"))
                );

                predicates.add(
                        available
                                ? availability
                                : cb.not(availability)
                );
            }

            if (search != null && !search.isBlank()) {

                String keyword = search.strip()
                        .toLowerCase(Locale.ROOT)
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_");

                String pattern = "%" + keyword + "%";

                predicates.add(
                        cb.or(
                                cb.like(
                                        cb.lower(root.get("name")),
                                        pattern,
                                        '!'
                                ),
                                cb.like(
                                        cb.lower(root.get("description")),
                                        pattern,
                                        '!'
                                )
                        )
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}