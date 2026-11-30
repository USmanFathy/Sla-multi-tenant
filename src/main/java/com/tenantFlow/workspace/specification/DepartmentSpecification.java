package com.tenantFlow.workspace.specification;

import com.tenantFlow.workspace.model.entity.Department;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DepartmentSpecification {

    public static Specification<Department> filter(
            String search,
            Boolean active
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            if (active != null) {

                predicates.add(
                        cb.equal(root.get("active"), active)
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