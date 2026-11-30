package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.Optional;
import java.util.UUID;

public interface RegistrationRepository
        extends JpaRepository<UserRegistrationRequest, UUID>,
        JpaSpecificationExecutor<UserRegistrationRequest> {

    boolean existsByEmailAndStatus(
            String email,
            RegistrationStatus status
    );

    boolean existsByUsernameAndStatus(
            String username,
            RegistrationStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserRegistrationRequest> findOneById(
            UUID id
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserRegistrationRequest>
    findOneByVerificationTokenHash(String verificationTokenHash);
}