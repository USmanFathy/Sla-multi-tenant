package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.model.dto.request.CreateTeamRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateTeamRequest;
import com.tenantFlow.workspace.model.dto.response.TeamResponse;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TeamMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    Team toEntity(CreateTeamRequest request);


    @Mapping(
            target = "departmentId",
            source = "department.id"
    )
    @Mapping(
            target = "departmentName",
            source = "department.name"
    )
    @Mapping(
            target = "departmentActive",
            source = "department.active"
    )
    @Mapping(
            target = "available",
            expression = "java(isAvailable(team))"
    )
    TeamResponse toResponse(Team team);


    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void updateEntity(
            UpdateTeamRequest request,
            @MappingTarget Team team
    );


    default boolean isAvailable(Team team) {

        return team.isActive()
                && team.getDepartment().isActive();
    }
}