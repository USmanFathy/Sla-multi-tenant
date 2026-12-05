package com.tenantFlow.ticket.repository;

import com.tenantFlow.ticket.model.entity.NumberSequence;
import com.tenantFlow.ticket.model.enums.SequenceName;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface NumberSequenceRepository
        extends JpaRepository<NumberSequence, SequenceName> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<NumberSequence> findOneByName(
            SequenceName name
    );
}