package com.tenantFlow.workspace.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tenantFlow.validation.annotation.Unique;
import com.tenantFlow.workspace.model.entity.Department;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Unique(
        entity = Department.class,
        field = "name",
        ignoreId = "id",
        database = Unique.Database.TENANT,
        message = "Department name already exists"
)
public class UpdateDepartmentRequest {

    @JsonIgnore
    private UUID id;

    @Size(min = 1, max = 100)
    @Pattern(
            regexp = ".*\\S.*",
            message = "Name cannot be blank"
    )
    private String name;

    @Size(max = 500)
    private String description;

    public void setName(String name) {

        this.name = name == null
                ? null
                : name.strip();
    }
}