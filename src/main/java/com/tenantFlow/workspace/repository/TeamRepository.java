package com.tenantFlow.workspace.repository;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.model.projection.TeamHierarchyRow;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.domain.Specification;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TeamRepository
        extends JpaRepository<Team, UUID>,
        JpaSpecificationExecutor<Team> {

    boolean existsByDepartment_Id(
            UUID departmentId
    );

    boolean existsByDepartment_IdAndName(
            UUID departmentId,
            String name
    );

    boolean existsByDepartment_IdAndNameAndIdNot(
            UUID departmentId,
            String name,
            UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Team> findOneById(UUID id);

    @EntityGraph(attributePaths = "department")
    Optional<Team> findWithDepartmentById(UUID id);

    @Override
    @EntityGraph(attributePaths = "department")
    Page<Team> findAll(
            Specification<Team> specification,
            Pageable pageable
    );
    @Query("""
    SELECT new com.tenantFlow.common.dto.LookupResponse(
        t.id,
        t.name
    )
    FROM Team t
    JOIN t.department d
    WHERE d.id = :departmentId
    AND t.active = true
    AND d.active = true
    ORDER BY t.name ASC, t.id ASC
    """)
    List<LookupResponse> findAvailableLookup(
            @Param("departmentId") UUID departmentId
    );
    @Query("""
    SELECT new com.tenantFlow.workspace.model.projection.TeamHierarchyRow(
        t.id,
        t.department.id,
        t.name,
        t.active
    )
    FROM Team t
    WHERE t.department.id IN :departmentIds
    ORDER BY t.name ASC, t.id ASC
    """)
    List<TeamHierarchyRow> findHierarchyTeams(

            @Param("departmentIds")
            Set<UUID> departmentIds
    );
}