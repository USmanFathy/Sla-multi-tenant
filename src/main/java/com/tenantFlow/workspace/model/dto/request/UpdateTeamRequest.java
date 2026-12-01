package com.tenantFlow.workspace.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.tenantFlow.validation.annotation.Unique;
import com.tenantFlow.workspace.model.entity.Team;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Unique(
        entity = Team.class,
        field = "name",
        ignoreId = "id",
        scopeField = "department.id",
        scopeValue = "departmentId",
        database = Unique.Database.TENANT,
        message = "Team name already exists in this department"
)
public class UpdateTeamRequest {

    @JsonIgnore
    private UUID id;

    @JsonIgnore
    private UUID departmentId;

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