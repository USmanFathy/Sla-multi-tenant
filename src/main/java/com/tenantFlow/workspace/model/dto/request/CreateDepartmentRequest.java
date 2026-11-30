package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.validation.annotation.Unique;
import com.tenantFlow.workspace.model.entity.Department;

import jakarta.validation.constraints.*;

public record CreateDepartmentRequest(

        @NotBlank
        @Size(max = 100)
        @Unique(
                entity = Department.class,
                field = "name",
                database = Unique.Database.TENANT,
                message = "Department name already exists"
        )
        String name,

        @Size(max = 500)
        String description

) {

    public CreateDepartmentRequest {
        name = name == null ? null : name.strip();
    }
}