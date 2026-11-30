package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository
        extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
    Optional<User> findByOwnerRegistrationId(
            UUID ownerRegistrationId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneByOwnerRegistrationId(
            UUID ownerRegistrationId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneById(UUID id);
    @EntityGraph(attributePaths = {
            "role",
            "role.permissions"
    })
    Optional<User> findOneByUsername(String username);
    @EntityGraph(attributePaths = {
            "role",
            "role.permissions"
    })
    Optional<User> findWithRoleById(UUID id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneByEmail(String email);
    boolean existsByRole_Id(UUID roleId);
}