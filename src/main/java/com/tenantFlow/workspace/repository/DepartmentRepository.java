package com.tenantFlow.workspace.repository;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.workspace.model.entity.Department;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository
        extends JpaRepository<Department, UUID>,
        JpaSpecificationExecutor<Department> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(
            String name,
            UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Department> findOneById(UUID id);
    @Query("""
    SELECT new com.tenantFlow.common.dto.LookupResponse(
        d.id,
        d.name
    )
    FROM Department d
    WHERE d.active = true
    ORDER BY d.name ASC, d.id ASC
    """)
    List<LookupResponse> findActiveLookup();
}