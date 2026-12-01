package com.tenantFlow.workspace.controller;

import com.tenantFlow.common.dto.*;

import com.tenantFlow.pagination.PaginationResponse;

import com.tenantFlow.workspace.model.dto.response.DepartmentManagerResponse;

import com.tenantFlow.workspace.service.DepartmentManagerService;

import com.tenantFlow.security.principal.TenantUserDetails;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/departments/{departmentId}")
@RequiredArgsConstructor
public class DepartmentManagerController {

    private final DepartmentManagerService
            departmentManagerService;


    @PostMapping("/managers")
    @PreAuthorize(
            "hasAuthority('departments.managers.assign')"
    )
    public BulkAssignmentResponse assignManagers(

            @PathVariable UUID departmentId,

            @Valid
            @RequestBody AssignUsersRequest request,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        return departmentManagerService.assignManagers(
                departmentId,
                request,
                actor.getId()
        );
    }


    @GetMapping("/managers")
    @PreAuthorize(
            "hasAuthority('departments.managers.view')"
    )
    public PaginationResponse<DepartmentManagerResponse>
    getManagers(

            @PathVariable UUID departmentId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size

    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(

                page,

                size,

                Sort.by("assignedAt")
                        .descending()
                        .and(Sort.by("id.userId"))
        );

        return departmentManagerService.getManagers(
                departmentId,
                pageable
        );
    }

    @GetMapping("/available-managers")
    @PreAuthorize(
            "hasAuthority('departments.managers.assign')"
    )
    public PaginationResponse<LookupResponse>
    getAvailableManagers(

            @PathVariable UUID departmentId,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size
        );

        return departmentManagerService
                .getAvailableManagers(
                        departmentId,
                        search,
                        pageable
                );
    }
    @DeleteMapping("/managers/{userId}")
    @PreAuthorize(
            "hasAuthority('departments.managers.remove')"
    )
    public ResponseEntity<Void> removeManager(

            @PathVariable UUID departmentId,

            @PathVariable UUID userId

    ) {

        departmentManagerService.removeManager(
                departmentId,
                userId
        );

        return ResponseEntity.noContent().build();
    }
}