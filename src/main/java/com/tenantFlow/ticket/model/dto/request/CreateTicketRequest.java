package com.tenantFlow.ticket.model.dto.request;

import com.tenantFlow.ticket.model.enums.TicketPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateTicketRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 10000)
        String description,

        @NotNull
        UUID teamId,

        TicketPriority priority

) {

    public CreateTicketRequest {

        if (title != null) {
            title = title.strip();
        }

        if (description != null) {
            description = description.strip();
        }

        if (priority == null) {
            priority = TicketPriority.MEDIUM;
        }
    }
}