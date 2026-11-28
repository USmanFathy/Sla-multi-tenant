package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.PasswordResetToken;
import com.tenantFlow.workspace.model.enums.PasswordTokenPurpose;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHash(
            String tokenHash
    );

    Optional<PasswordResetToken> findByUser_IdAndPurpose(
            UUID userId,
            PasswordTokenPurpose purpose
    );
    @Query("""
    SELECT t.user.id
    FROM PasswordResetToken t
    WHERE t.tokenHash = :tokenHash
    """)
    Optional<UUID> findUserIdByTokenHash(
            @Param("tokenHash") String tokenHash
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findOneByTokenHash(
            String tokenHash
    );
}