package com.tenantFlow.workspace.service;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.storage.StorageService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.workspace.model.dto.request.UpdateRegistrationStatusRequest;
import com.tenantFlow.workspace.model.dto.response.RegistrationResponse;
import com.tenantFlow.workspace.model.entity.Permission;
import com.tenantFlow.workspace.model.entity.Role;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.model.mapper.RegistrationMapper;
import com.tenantFlow.workspace.repository.RegistrationRepository;
import com.tenantFlow.workspace.repository.RoleRepository;
import com.tenantFlow.workspace.repository.UserRepository;
import com.tenantFlow.workspace.specification.RegistrationSpecification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationManagementService {

    private final RegistrationRepository
            registrationRepository;
    private final StorageService storageService;
    private final RegistrationMapper registrationMapper;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;
    @Transactional("tenantTransactionManager")
    public RegistrationResponse updateStatus(
            UUID id,
            UpdateRegistrationStatusRequest request,
            UUID reviewerId,
            Set<String> actorPermissions
    ) {

        String requiredPermission = switch (request.status()) {

            case APPROVED -> "registrations.approve";

            case REJECTED -> "registrations.reject";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid registration status"
            );
        };

        if (!actorPermissions.contains(requiredPermission)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        UserRegistrationRequest registration =
                registrationRepository.findOneById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Registration request not found"
                                )
                        );

        if (registration.getStatus()
                != RegistrationStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration already reviewed"
            );
        }

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Invalid reviewer"
                        )
                );

        switch (request.status()) {

            case APPROVED -> approve(
                    registration,
                    request.roleId(),
                    actorPermissions
            );

            case REJECTED -> reject(
                    registration,
                    request.reason()
            );

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status"
            );
        }

        registration.setStatus(request.status());

        registration.setReviewedBy(reviewer);

        registration.setReviewedAt(
                LocalDateTime.now(ZoneOffset.UTC)
        );

        registration.setPasswordHash(null);

        registration.setVerificationTokenHash(null);

        registration.setVerificationExpiresAt(null);

        RegistrationResponse response =
                registrationMapper.toResponse(registration);

        if (request.status() == RegistrationStatus.APPROVED) {

            registrationRepository.delete(registration);
        }

        return response;
    }

    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<RegistrationResponse> getAll(

            RegistrationStatus status,

            Boolean verified,

            String search,

            Pageable pageable

    ) {

        Specification<UserRegistrationRequest> specification =
                RegistrationSpecification.filter(
                        status,
                        verified,
                        search
                );

        Page<RegistrationResponse> result =
                registrationRepository
                        .findAll(specification, pageable)
                        .map(registrationMapper::toResponse);

        return PaginationResponse.from(result);
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public RegistrationResponse getById(UUID id) {

        UserRegistrationRequest registration =
                registrationRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Registration request not found"
                                )
                        );

        return registrationMapper.toResponse(registration);
    }
    private void approve(
            UserRegistrationRequest registration,
            UUID roleId,
            Set<String> actorPermissions
    ) {

        if (registration.getEmailVerifiedAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is not verified"
            );
        }

        if (registration.getPasswordHash() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration password is missing"
            );
        }

        if (userRepository.existsByUsername(
                registration.getUsername()
        ) || userRepository.existsByEmail(
                registration.getEmail()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User already exists"
            );
        }

        Role role = roleRepository.findOneById(roleId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Role not found"
                        )
                );

        if (role.isSystem()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "System roles cannot be assigned"
            );
        }

        boolean allowed = role.getPermissions()
                .stream()
                .map(Permission::getName)
                .allMatch(actorPermissions::contains);

        if (!allowed) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot assign a more privileged role"
            );
        }

        User user = registrationMapper.toUser(registration);

        user.setRole(role);

        user.setStatus(UserStatus.ACTIVE);

        user.setAvatarKey(null);

        userRepository.saveAndFlush(user);

        transferAvatar(registration, user);

        registration.setAvatarKey(null);

        registration.setRejectionReason(null);
    }
    private void reject(
            UserRegistrationRequest registration,
            String reason
    ) {

        registration.setRejectionReason(reason.strip());
    }
    private void transferAvatar(
            UserRegistrationRequest registration,
            User user
    ) {

        String oldKey = registration.getAvatarKey();

        if (oldKey == null || oldKey.isBlank()) {
            return;
        }

        String directory = "user-avatars/"
                + TenantContext.getTenantId()
                + "/"
                + user.getId();

        String newKey = storageService.copy(
                oldKey,
                directory
        );

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {
                                safeDelete(oldKey);
                            }

                            @Override
                            public void afterCompletion(int status) {

                                if (status == STATUS_ROLLED_BACK) {
                                    safeDelete(newKey);
                                }
                            }
                        }
                );

        user.setAvatarKey(newKey);
    }
    private void safeDelete(String key) {

        try {

            storageService.delete(key);

        } catch (RuntimeException e) {

            log.error(
                    "Failed to delete storage file: {}",
                    key,
                    e
            );
        }
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public Resource getAvatar(UUID id) {

        UserRegistrationRequest registration =
                registrationRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Registration not found"
                                )
                        );

        String key = registration.getAvatarKey();

        if (key == null || key.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Avatar not found"
            );
        }

        return storageService.read(key);
    }
}