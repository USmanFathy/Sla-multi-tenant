package com.tenantFlow.workspace.model.dto.request;

import com.tenantFlow.validation.annotation.Unique;
import com.tenantFlow.workspace.model.entity.Team;

import jakarta.validation.constraints.*;

import java.util.UUID;

@Unique(
        entity = Team.class,
        field = "name",
        scopeField = "department.id",
        scopeValue = "departmentId",
        database = Unique.Database.TENANT,
        message = "Team name already exists in this department"
)
public record CreateTeamRequest(

        @NotNull
        UUID departmentId,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 500)
        String description

) {

    public CreateTeamRequest {

        name = name == null
                ? null
                : name.strip();
    }
}