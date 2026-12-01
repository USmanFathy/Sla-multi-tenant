package com.tenantFlow.workspace.controller;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.common.dto.UpdateActiveStatusRequest;
import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.pagination.PaginationUtils;
import com.tenantFlow.workspace.model.dto.request.*;
import com.tenantFlow.workspace.model.dto.response.TeamResponse;
import com.tenantFlow.workspace.service.TeamService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    @GetMapping
    @PreAuthorize("hasAuthority('teams.view')")
    public PaginationResponse<TeamResponse> getAll(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            UUID departmentId,

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(required = false)
            Boolean available,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt,desc")
            String sort

    ) {

        Pageable pageable = PaginationUtils.create(
                page,
                size,
                sort,
                Set.of(
                        "name",
                        "createdAt",
                        "updatedAt",
                        "active"
                )
        );

        return teamService.getAll(
                search,
                departmentId,
                active,
                available,
                pageable
        );
    }
    @GetMapping("/lookup")
    @PreAuthorize("hasAuthority('teams.view')")
    public List<LookupResponse> getLookup(

            @RequestParam UUID departmentId

    ) {

        return teamService.getLookup(departmentId);
    }
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('teams.manage-status')")
    public TeamResponse updateStatus(

            @PathVariable UUID id,

            @Valid
            @RequestBody UpdateActiveStatusRequest request

    ) {

        return teamService.updateStatus(
                id,
                request
        );
    }

    @PostMapping
    @PreAuthorize("hasAuthority('teams.create')")
    public ResponseEntity<TeamResponse> create(

            @Valid
            @RequestBody CreateTeamRequest request

    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(teamService.create(request));
    }


    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('teams.update')")
    public TeamResponse update(

            @PathVariable UUID id,

            @RequestBody UpdateTeamRequest request

    ) throws BindException {

        return teamService.update(id, request);
    }


    @PatchMapping("/{id}/department")
    @PreAuthorize(
            "hasAuthority('teams.change-department')"
    )
    public TeamResponse changeDepartment(

            @PathVariable UUID id,

            @Valid
            @RequestBody ChangeTeamDepartmentRequest request

    ) {

        return teamService.changeDepartment(id, request);
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('teams.view')")
    public TeamResponse getById(
            @PathVariable UUID id
    ) {

        return teamService.getById(id);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('teams.delete')")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id
    ) {

        teamService.delete(id);

        return ResponseEntity.noContent().build();
    }
}