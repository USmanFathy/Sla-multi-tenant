package com.tenantFlow.workspace.controller;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.common.dto.UpdateActiveStatusRequest;
import com.tenantFlow.workspace.model.dto.request.CreateDepartmentRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateDepartmentRequest;

import com.tenantFlow.workspace.model.dto.response.DepartmentResponse;
import com.tenantFlow.workspace.service.DepartmentService;

import jakarta.validation.Valid;
import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.validation.BindException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;
import com.tenantFlow.pagination.PaginationResponse;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    private final Validator validator;

    @GetMapping("/lookup")
    @PreAuthorize("""
    hasAnyAuthority(
        'departments.view',
        'teams.create',
        'teams.change-department'
    )
    """)
    public List<LookupResponse> getLookup() {

        return departmentService.getLookup();
    }
    @PostMapping
    @PreAuthorize("hasAuthority('departments.create')")
    public ResponseEntity<DepartmentResponse> create(

            @Valid
            @RequestBody CreateDepartmentRequest request

    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(departmentService.create(request));
    }


    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('departments.update')")
    public DepartmentResponse update(

            @PathVariable UUID id,

            @RequestBody UpdateDepartmentRequest request

    ) throws BindException {

        request.setId(id);

        BeanPropertyBindingResult errors =
                new BeanPropertyBindingResult(
                        request,
                        "updateDepartmentRequest"
                );

        new SpringValidatorAdapter(validator)
                .validate(request, errors);

        if (errors.hasErrors()) {

            throw new BindException(errors);
        }

        return departmentService.update(id, request);
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('departments.view')")
    public DepartmentResponse getById(
            @PathVariable UUID id
    ) {

        return departmentService.getById(id);
    }
    @GetMapping
    @PreAuthorize("hasAuthority('departments.view')")
    public PaginationResponse<DepartmentResponse> getAll(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt,desc")
            String sort

    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        String[] sorting = sort.split(",", -1);

        Set<String> allowedFields = Set.of(
                "name",
                "createdAt",
                "updatedAt",
                "active"
        );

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

        Sort ordering = Sort
                .by(direction, sorting[0])
                .and(Sort.by(direction, "id"));

        Pageable pageable = PageRequest.of(
                page,
                size,
                ordering
        );

        return departmentService.getAll(
                search,
                active,
                pageable
        );
    }
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('departments.manage-status')")
    public DepartmentResponse updateStatus(

            @PathVariable UUID id,

            @Valid
            @RequestBody UpdateActiveStatusRequest request

    ) {

        return departmentService.updateStatus(
                id,
                request
        );
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('departments.delete')")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id
    ) {

        departmentService.delete(id);

        return ResponseEntity.noContent().build();
    }
}