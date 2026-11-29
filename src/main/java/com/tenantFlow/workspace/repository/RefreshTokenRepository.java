package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.RefreshToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    @Query("""
        SELECT t.user.id
        FROM RefreshToken t
        WHERE t.tokenHash = :tokenHash
    """)
    Optional<UUID> findUserIdByTokenHash(
            @Param("tokenHash") String tokenHash
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findOneByTokenHash(
            String tokenHash
    );
    @Modifying
    @Query("""
    UPDATE RefreshToken t
    SET t.revokedAt = :now
    WHERE t.user.id = :userId
    AND t.revokedAt IS NULL
""")
    int revokeAllByUserId(
            @Param("userId") UUID userId,
            @Param("now") LocalDateTime now
    );
}