package com.tenantFlow.pagination;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

public final class PaginationUtils {

    private PaginationUtils() {}

    public static Pageable create(
            int page,
            int size,
            String sort,
            Set<String> allowedFields
    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        String[] sorting = sort.split(",", -1);

        if (sorting.length != 2
                || !allowedFields.contains(sorting[0])
                || (!sorting[1].equalsIgnoreCase("asc")
                && !sorting[1].equalsIgnoreCase("desc"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting parameters"
            );
        }

        Sort.Direction direction =
                Sort.Direction.fromString(sorting[1]);

        Sort ordering =
                Sort.by(direction, sorting[0]);

        if (!sorting[0].equals("id")) {

            ordering = ordering.and(
                    Sort.by(direction, "id")
            );
        }

        return PageRequest.of(
                page,
                size,
                ordering
        );
    }
}