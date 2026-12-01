package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.DepartmentManager;
import com.tenantFlow.workspace.model.entity.DepartmentManagerId;
import com.tenantFlow.workspace.model.projection.DepartmentManagerRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface DepartmentManagerRepository
        extends JpaRepository<
        DepartmentManager,
        DepartmentManagerId
        > {

    boolean existsById_DepartmentId(
            UUID departmentId
    );

    boolean existsById_UserId(
            UUID userId
    );

    boolean existsById_DepartmentIdAndId_UserId(
            UUID departmentId,
            UUID userId
    );

    @EntityGraph(attributePaths = "user")
    Page<DepartmentManager> findAllById_DepartmentId(
            UUID departmentId,
            Pageable pageable
    );

    @Query("""
        SELECT m.id.userId
        FROM DepartmentManager m
        WHERE m.id.departmentId = :departmentId
        AND m.id.userId IN :userIds
        """)
    Set<UUID> findExistingManagerIds(

            @Param("departmentId")
            UUID departmentId,

            @Param("userIds")
            Set<UUID> userIds
    );
    @Query("""
    SELECT new com.tenantFlow.workspace.model.projection.DepartmentManagerRow(
        m.id.departmentId,
        m.id.userId,
        u.name
    )
    FROM DepartmentManager m
    JOIN m.user u
    WHERE m.id.departmentId IN :departmentIds
    ORDER BY u.name ASC, u.id ASC
    """)
    List<DepartmentManagerRow> findHierarchyManagers(

            @Param("departmentIds")
            Set<UUID> departmentIds
    );
}