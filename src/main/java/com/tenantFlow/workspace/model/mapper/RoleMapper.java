package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.Role;
import com.tenantFlow.workspace.model.entity.Permission;
import com.tenantFlow.workspace.model.dto.request.CreateRoleRequest;
import com.tenantFlow.workspace.model.dto.response.RoleResponse;

import org.mapstruct.*;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    Role toEntity(CreateRoleRequest request);


    @Mapping(
            target = "permissions",
            source = "permissions",
            qualifiedByName = "permissionNames"
    )
    RoleResponse toResponse(Role role);


    List<RoleResponse> toResponseList(List<Role> roles);


    @Named("permissionNames")
    default List<String> permissionNames(
            Set<Permission> permissions
    ) {

        return permissions.stream()
                .map(Permission::getName)
                .sorted()
                .toList();
    }
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void updateEntity(
            CreateRoleRequest request,
            @MappingTarget Role role
    );
}