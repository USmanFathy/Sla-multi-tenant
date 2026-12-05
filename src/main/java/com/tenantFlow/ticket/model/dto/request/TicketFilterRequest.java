package com.tenantFlow.ticket.model.dto.request;

import com.tenantFlow.ticket.model.enums.TicketPriority;
import com.tenantFlow.ticket.model.enums.TicketStatus;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TicketFilterRequest(

        @Size(max = 200)
        String search,

        TicketStatus status,

        TicketPriority priority,

        UUID teamId,

        UUID departmentId,

        UUID assigneeId,

        UUID requesterId,

        @Positive
        Long ticketNumber

) {
}