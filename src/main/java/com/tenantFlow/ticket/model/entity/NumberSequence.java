package com.tenantFlow.ticket.model.entity;

import com.tenantFlow.ticket.model.enums.SequenceName;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "number_sequences")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NumberSequence {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private SequenceName name;

    @Column(nullable = false)
    private long lastNumber;

    public long increment() {

        this.lastNumber =
                Math.incrementExact(this.lastNumber);

        return this.lastNumber;
    }
}