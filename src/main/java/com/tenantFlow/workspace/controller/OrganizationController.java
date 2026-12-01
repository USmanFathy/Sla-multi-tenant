package com.tenantFlow.workspace.controller;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.pagination.PaginationUtils;

import com.tenantFlow.workspace.model.dto.response.DepartmentHierarchyResponse;

import com.tenantFlow.workspace.service.OrganizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/organization")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @GetMapping("/hierarchy")
    @PreAuthorize("""
        hasAuthority('departments.view') and
        hasAuthority('departments.managers.view') and
        hasAuthority('teams.view') and
        hasAuthority('teams.members.view')
        """)
    public PaginationResponse<DepartmentHierarchyResponse>
    getHierarchy(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size

    ) {

        Pageable pageable = PaginationUtils.create(
                page,
                size,
                "name,asc",
                Set.of("name")
        );

        return organizationService.getHierarchy(pageable);
    }
}