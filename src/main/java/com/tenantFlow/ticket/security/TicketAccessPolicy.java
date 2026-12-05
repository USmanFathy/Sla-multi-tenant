package com.tenantFlow.ticket.security;

import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.ticket.model.entity.Ticket;
import com.tenantFlow.ticket.specification.TicketSpecification;
import com.tenantFlow.workspace.service.OrganizationScopeService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TicketAccessPolicy {

    private final OrganizationScopeService
            organizationScopeService;

    public void requireView(
            TenantUserDetails actor,
            Ticket ticket
    ) {

        if (hasPermission(actor, "tickets.view")) {
            return;
        }

        if (!hasPermission(actor, "tickets.view.scoped")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        UUID userId = actor.getId();

        boolean allowed =

                ticket.getRequester()
                        .getId()
                        .equals(userId)

                        ||

                        organizationScopeService.isTeamMember(
                                userId,
                                ticket.getTeam().getId()
                        )

                        ||

                        organizationScopeService.isDepartmentManager(
                                userId,
                                ticket.getTeam()
                                        .getDepartment()
                                        .getId()
                        );

        if (!allowed) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ticket not found"
            );
        }
    }
    public Specification<Ticket> viewScope(
            TenantUserDetails actor
    ) {

        if (hasPermission(actor, "tickets.view")) {

            return (root, query, cb) ->
                    cb.conjunction();
        }

        if (hasPermission(actor, "tickets.view.scoped")) {

            return TicketSpecification.visibleTo(
                    actor.getId()
            );
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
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