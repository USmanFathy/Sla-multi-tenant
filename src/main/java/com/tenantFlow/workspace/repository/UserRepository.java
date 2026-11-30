package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository
        extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    boolean existsByUsernameAndIdNot(
            String username,
            UUID id
    );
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
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneByEmail(String email);
    boolean existsByRole_Id(UUID roleId);

    @Override
    @EntityGraph(attributePaths = {"role"})
    Page<User> findAll(
            Specification<User> specification,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"role"})
    Optional<User> findWithRoleById(UUID id);
}