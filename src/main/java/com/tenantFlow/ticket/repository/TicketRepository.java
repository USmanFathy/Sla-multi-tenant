package com.tenantFlow.ticket.repository;

import com.tenantFlow.ticket.model.entity.Ticket;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface TicketRepository
        extends JpaRepository<Ticket, UUID>,
        JpaSpecificationExecutor<Ticket> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findOneById(UUID id);

    boolean existsByTeam_Id(UUID teamId);
    @EntityGraph(attributePaths = {
            "team",
            "team.department",
            "requester",
            "assignee"
    })
    Optional<Ticket> findDetailsById(UUID id);
    @Override
    @EntityGraph(attributePaths = {
            "team",
            "team.department",
            "requester",
            "assignee"
    })
    Page<Ticket> findAll(
            Specification<Ticket> spec,
            Pageable pageable
    );
}