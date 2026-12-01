package com.tenantFlow.workspace.controller;

import com.tenantFlow.common.dto.AssignUsersRequest;
import com.tenantFlow.common.dto.BulkAssignmentResponse;
import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.dto.request.UpdateTeamMemberRoleRequest;
import com.tenantFlow.workspace.model.dto.response.TeamMemberResponse;
import com.tenantFlow.workspace.service.TeamMemberService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/teams/{teamId}/members")
@RequiredArgsConstructor
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    @GetMapping
    @PreAuthorize("""
        hasAnyAuthority(
            'teams.members.view',
            'teams.members.view.scoped'
        )
        """)
    public PaginationResponse<TeamMemberResponse> getMembers(

            @PathVariable UUID teamId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        Pageable pageable = createPageable(
                page,
                size,
                Sort.by("joinedAt")
                        .descending()
                        .and(Sort.by("id.userId"))
        );

        return teamMemberService.getMembers(
                teamId,
                pageable,
                actor
        );
    }


    @PostMapping
    @PreAuthorize("""
    hasAnyAuthority(
        'teams.members.add',
        'teams.members.add.scoped'
    )
    """)
    public BulkAssignmentResponse addMembers(

            @PathVariable UUID teamId,

            @Valid
            @RequestBody AssignUsersRequest request,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        return teamMemberService.addMembers(
                teamId,
                request,
                actor
        );
    }
    @DeleteMapping("/{userId}")
    @PreAuthorize("""
    hasAnyAuthority(
        'teams.members.remove',
        'teams.members.remove.scoped'
    )
    """)
    public ResponseEntity<Void> removeMember(

            @PathVariable UUID teamId,

            @PathVariable UUID userId,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        teamMemberService.removeMember(
                teamId,
                userId,
                actor
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/role")
    @PreAuthorize(
            "hasAuthority('teams.members.manage-leader')"
    )
    public TeamMemberResponse updateRole(

            @PathVariable UUID teamId,

            @PathVariable UUID userId,

            @Valid
            @RequestBody UpdateTeamMemberRoleRequest request

    ) {

        return teamMemberService.updateRole(
                teamId,
                userId,
                request
        );
    }


    private Pageable createPageable(
            int page,
            int size,
            Sort sort
    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        return PageRequest.of(page, size, sort);
    }
}