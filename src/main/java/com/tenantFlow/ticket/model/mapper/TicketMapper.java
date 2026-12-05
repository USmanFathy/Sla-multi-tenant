package com.tenantFlow.ticket.model.mapper;

import com.tenantFlow.ticket.model.entity.Ticket;
import com.tenantFlow.ticket.model.dto.request.CreateTicketRequest;
import com.tenantFlow.ticket.model.dto.response.TicketResponse;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "priority", source = "priority")
    Ticket toEntity(CreateTicketRequest request);


    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "teamName", source = "team.name")

    @Mapping(
            target = "departmentId",
            source = "team.department.id"
    )
    @Mapping(
            target = "departmentName",
            source = "team.department.name"
    )

    @Mapping(target = "requesterId", source = "requester.id")
    @Mapping(target = "requesterName", source = "requester.name")

    @Mapping(target = "assigneeId", source = "assignee.id")
    @Mapping(target = "assigneeName", source = "assignee.name")
    @Mapping(target = "reference", source = "reference")
    TicketResponse toResponse(Ticket ticket);
}