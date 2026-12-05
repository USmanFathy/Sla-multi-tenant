package com.tenantFlow.ticket.controller;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.pagination.PaginationUtils;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.ticket.model.dto.request.CreateTicketRequest;
import com.tenantFlow.ticket.model.dto.request.TicketFilterRequest;
import com.tenantFlow.ticket.model.dto.response.TicketResponse;
import com.tenantFlow.ticket.service.TicketService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasAuthority('tickets.create')")
    public ResponseEntity<TicketResponse> createTicket(

            @Valid
            @RequestBody CreateTicketRequest request,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        TicketResponse response =
                ticketService.createTicket(request, actor);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }
    @GetMapping("/{id}")
    @PreAuthorize("""
    hasAnyAuthority(
        'tickets.view',
        'tickets.view.scoped'
    )
    """)
    public TicketResponse getTicket(

            @PathVariable UUID id,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        return ticketService.getTicket(id, actor);
    }
    @GetMapping
    @PreAuthorize("""
    hasAnyAuthority(
        'tickets.view',
        'tickets.view.scoped'
    )
    """)
    public PaginationResponse<TicketResponse> getTickets(

            @Valid
            @ModelAttribute TicketFilterRequest filter,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size,

            @RequestParam(defaultValue = "createdAt,desc")
            String sort,

            @AuthenticationPrincipal TenantUserDetails actor

    ) {

        Pageable pageable = PaginationUtils.create(
                page,
                size,
                sort,
                Set.of(
                        "createdAt",
                        "updatedAt",
                        "ticketNumber",
                        "title"
                )
        );

        return ticketService.getTickets(
                filter,
                pageable,
                actor
        );
    }
}