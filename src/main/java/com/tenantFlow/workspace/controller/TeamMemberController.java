package com.tenantFlow.workspace.controller;

import com.tenantFlow.common.dto.AssignUsersRequest;
import com.tenantFlow.common.dto.BulkAssignmentResponse;
import com.tenantFlow.security.principal.TenantUserDetails;

import com.tenantFlow.workspace.model.dto.request.UpdateTeamMemberRoleRequest;
import com.tenantFlow.workspace.model.dto.response.TeamMemberResponse;
import com.tenantFlow.workspace.service.TeamMemberService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/teams/{teamId}/members")
@RequiredArgsConstructor
public class TeamMemberController {

    private final TeamMemberService teamMemberService;


    @PostMapping
    @PreAuthorize("hasAuthority('teams.members.add')")
    public BulkAssignmentResponse addMembers(

            @PathVariable UUID teamId,

            @Valid
            @RequestBody AssignUsersRequest request,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        return teamMemberService.addMembers(
                teamId,
                request,
                actor.getId()
        );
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
}