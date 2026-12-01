package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.TeamMember;
import com.tenantFlow.workspace.model.dto.response.TeamMemberResponse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeamMemberMapper {

    @Mapping(target = "userId", source = "id.userId")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "username", source = "user.username")
    TeamMemberResponse toResponse(TeamMember member);

}