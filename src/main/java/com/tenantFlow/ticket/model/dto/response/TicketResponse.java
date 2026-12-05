package com.tenantFlow.ticket.model.dto.response;

import com.tenantFlow.ticket.model.enums.TicketStatus;
import com.tenantFlow.ticket.model.enums.TicketPriority;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketResponse(

        UUID id,

        long ticketNumber,

        String reference,

        String title,

        String description,

        TicketStatus status,

        TicketPriority priority,

        UUID teamId,

        String teamName,

        UUID departmentId,

        String departmentName,

        UUID requesterId,

        String requesterName,

        UUID assigneeId,

        String assigneeName,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}