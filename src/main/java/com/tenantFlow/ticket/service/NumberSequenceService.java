package com.tenantFlow.ticket.service;

import com.tenantFlow.ticket.model.entity.NumberSequence;
import com.tenantFlow.ticket.model.enums.SequenceName;
import com.tenantFlow.ticket.repository.NumberSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NumberSequenceService {

    private final NumberSequenceRepository
            numberSequenceRepository;

    @Transactional(
            value = "tenantTransactionManager",
            propagation = Propagation.MANDATORY
    )
    public long next(SequenceName name) {

        NumberSequence sequence =
                numberSequenceRepository
                        .findOneByName(name)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Sequence not configured"
                                )
                        );

        return sequence.increment();
    }
}