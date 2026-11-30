package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository
        extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(String name);
    @EntityGraph(attributePaths = "permissions")
    List<Role> findAllByOrderByNameAsc();

    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findWithPermissionsById(UUID id);

    boolean existsByName(String name);
    boolean existsByNameAndIdNot(
            String name,
            UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Role> findOneById(UUID id);

}