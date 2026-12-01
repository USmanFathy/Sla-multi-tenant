package com.tenantFlow.workspace.security;

import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.service.OrganizationScopeService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class TeamAccessPolicy {

    private final OrganizationScopeService
            organizationScopeService;

    public void requireMembersView(
            TenantUserDetails actor,
            Team team
    ) {

        requireAccess(
                actor,
                team,
                "teams.members.view",
                "teams.members.view.scoped"
        );
    }

    public void requireMembersAdd(
            TenantUserDetails actor,
            Team team
    ) {

        requireAccess(
                actor,
                team,
                "teams.members.add",
                "teams.members.add.scoped"
        );
    }

    public void requireMembersRemove(
            TenantUserDetails actor,
            Team team
    ) {

        requireAccess(
                actor,
                team,
                "teams.members.remove",
                "teams.members.remove.scoped"
        );
    }

    private void requireAccess(
            TenantUserDetails actor,
            Team team,
            String globalPermission,
            String scopedPermission
    ) {

        if (hasPermission(actor, globalPermission)) {
            return;
        }

        if (!hasPermission(actor, scopedPermission)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        if (!organizationScopeService.canManageTeam(
                actor.getId(),
                team
        )) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Team not found"
            );
        }
    }

    private boolean hasPermission(
            TenantUserDetails actor,
            String permission
    ) {

        return actor.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        permission.equals(
                                authority.getAuthority()
                        )
                );
    }
}