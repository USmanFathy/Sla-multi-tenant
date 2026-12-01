package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.DepartmentManager;

import com.tenantFlow.workspace.model.dto.response.DepartmentManagerResponse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentManagerMapper {

    @Mapping(target = "userId", source = "id.userId")

    @Mapping(target = "name", source = "user.name")

    @Mapping(target = "username", source = "user.username")

    DepartmentManagerResponse toResponse(
            DepartmentManager manager
    );
}