package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository
        extends JpaRepository<Permission, UUID> {

    Optional<Permission> findByName(String name);

    boolean existsByName(String name);
    List<Permission> findAllByNameIn(
            Collection<String> names
    );

    List<Permission> findAllByOrderByNameAsc();
}