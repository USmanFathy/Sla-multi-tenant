package com.tenantFlow.workspace.model.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "department_managers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DepartmentManager {

    @EmbeddedId
    private DepartmentManagerId id;

    @MapsId("departmentId")
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "department_id",
            nullable = false
    )
    private Department department;

    @MapsId("userId")
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @Column(
            name = "assigned_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime assignedAt;

    @Column(
            name = "assigned_by",
            updatable = false
    )
    private UUID assignedBy;

    public DepartmentManager(
            Department department,
            User user,
            UUID assignedBy
    ) {

        this.id = new DepartmentManagerId(
                department.getId(),
                user.getId()
        );

        this.department = department;

        this.user = user;

        this.assignedBy = assignedBy;

        this.assignedAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }
}