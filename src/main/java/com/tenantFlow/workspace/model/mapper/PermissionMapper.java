package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.Permission;
import com.tenantFlow.workspace.model.dto.response.PermissionResponse;

import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    PermissionResponse toResponse(Permission permission);

    List<PermissionResponse> toResponseList(
            List<Permission> permissions
    );
}