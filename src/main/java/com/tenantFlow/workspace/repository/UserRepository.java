package com.tenantFlow.workspace.repository;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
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
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT u
    FROM User u
    WHERE u.id IN :ids
    ORDER BY u.id
    """)
    List<User> findAllByIdsForUpdate(
            @Param("ids") Set<UUID> ids
    );
    @Query(
            value = """
        SELECT new com.tenantFlow.common.dto.LookupResponse(
            u.id,
            u.name
        )
        FROM User u
        WHERE u.status = :status

        AND NOT EXISTS (
            SELECT 1
            FROM DepartmentManager dm
            WHERE dm.id.departmentId = :departmentId
            AND dm.id.userId = u.id
        )

        AND (
            LOWER(u.name) LIKE :pattern ESCAPE '!'
            OR LOWER(u.username) LIKE :pattern ESCAPE '!'
        )

        ORDER BY u.name ASC, u.id ASC
        """,

            countQuery = """
        SELECT COUNT(u)
        FROM User u
        WHERE u.status = :status

        AND NOT EXISTS (
            SELECT 1
            FROM DepartmentManager dm
            WHERE dm.id.departmentId = :departmentId
            AND dm.id.userId = u.id
        )

        AND (
            LOWER(u.name) LIKE :pattern ESCAPE '!'
            OR LOWER(u.username) LIKE :pattern ESCAPE '!'
        )
        """
    )
    Page<LookupResponse> findAvailableManagers(

            @Param("departmentId")
            UUID departmentId,

            @Param("status")
            UserStatus status,

            @Param("pattern")
            String pattern,

            Pageable pageable
    );
}