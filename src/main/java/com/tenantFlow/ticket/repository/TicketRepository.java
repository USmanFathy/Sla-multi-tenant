package com.tenantFlow.ticket.repository;

import com.tenantFlow.ticket.model.entity.Ticket;

import jakarta.persistence.LockModeType;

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
}