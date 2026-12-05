package com.tenantFlow.ticket.service;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.ticket.model.dto.request.CreateTicketRequest;
import com.tenantFlow.ticket.model.dto.request.TicketFilterRequest;
import com.tenantFlow.ticket.model.dto.response.TicketResponse;
import com.tenantFlow.ticket.model.entity.Ticket;
import com.tenantFlow.ticket.model.enums.SequenceName;
import com.tenantFlow.ticket.model.enums.TicketStatus;
import com.tenantFlow.ticket.model.mapper.TicketMapper;
import com.tenantFlow.ticket.repository.TicketRepository;
import com.tenantFlow.ticket.security.TicketAccessPolicy;
import com.tenantFlow.ticket.specification.TicketSpecification;
import com.tenantFlow.workspace.model.entity.Department;
import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.repository.DepartmentRepository;
import com.tenantFlow.workspace.repository.TeamRepository;
import com.tenantFlow.workspace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    private final TeamRepository teamRepository;

    private final DepartmentRepository departmentRepository;

    private final UserRepository userRepository;

    private final TicketMapper ticketMapper;
    private final TicketAccessPolicy ticketAccessPolicy;
    private final NumberSequenceService numberSequenceService;
    @Transactional("tenantTransactionManager")
    public TicketResponse createTicket(
            CreateTicketRequest request,
            TenantUserDetails actor
    ) {

        Team team = teamRepository
                .findOneById(request.teamId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team not found"
                        )
                );

        Department department = departmentRepository
                .findOneById(team.getDepartment().getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"
                        )
                );

        if (!team.isActive() || !department.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team is unavailable"
            );
        }

        User requester = userRepository
                .findOneById(actor.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )
                );

        if (requester.getStatus() != UserStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User is not active"
            );
        }

        Ticket ticket = ticketMapper.toEntity(request);

        ticket.setTeam(team);
        ticket.setRequester(requester);
        ticket.setStatus(TicketStatus.OPEN);

        long number = numberSequenceService.next(
                SequenceName.TICKET
        );

        ticket.setTicketNumber(number);

        Ticket savedTicket =
                ticketRepository.saveAndFlush(ticket);

        return ticketMapper.toResponse(savedTicket);
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public TicketResponse getTicket(UUID id, TenantUserDetails actor) {

        Ticket ticket = ticketRepository.findDetailsById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ticket not found"
                        )
                );

        ticketAccessPolicy.requireView(actor, ticket);

        return ticketMapper.toResponse(ticket);
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<TicketResponse> getTickets(

            TicketFilterRequest filter,

            Pageable pageable,

            TenantUserDetails actor

    ) {

        Specification<Ticket> scope =
                ticketAccessPolicy.viewScope(actor);

        Specification<Ticket> filters =
                TicketSpecification.filters(filter);

        Specification<Ticket> specification =
                scope.and(filters);

        Page<Ticket> tickets =
                ticketRepository.findAll(
                        specification,
                        pageable
                );

        return PaginationResponse.from(
                tickets.map(ticketMapper::toResponse)
        );
    }
}