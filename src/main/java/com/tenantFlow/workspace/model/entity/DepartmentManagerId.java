package com.tenantFlow.workspace.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DepartmentManagerId
        implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;
}