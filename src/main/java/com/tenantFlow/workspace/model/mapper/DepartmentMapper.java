package com.tenantFlow.workspace.model.mapper;

import com.tenantFlow.workspace.model.entity.Department;
import com.tenantFlow.workspace.model.dto.request.CreateDepartmentRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateDepartmentRequest;
import com.tenantFlow.workspace.model.dto.response.DepartmentResponse;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    Department toEntity(CreateDepartmentRequest request);


    DepartmentResponse toResponse(Department department);


    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void updateEntity(
            UpdateDepartmentRequest request,
            @MappingTarget Department department
    );
}