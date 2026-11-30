package com.tenantFlow.workspace.service;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.workspace.model.dto.request.UpdateUserStatusRequest;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.entity.Permission;
import com.tenantFlow.workspace.model.entity.Role;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.model.mapper.UserMapper;
import com.tenantFlow.workspace.repository.RefreshTokenRepository;
import com.tenantFlow.workspace.repository.RoleRepository;
import com.tenantFlow.workspace.repository.UserRepository;
import com.tenantFlow.workspace.specification.UserSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    private final UserMapper userMapper;

    private final RoleRepository roleRepository;

    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<UserResponse> getAll(

            UserStatus status,

            UUID roleId,

            String search,

            Pageable pageable

    ) {

        Specification<User> specification =
                UserSpecification.filter(
                        status,
                        roleId,
                        search
                );

        Page<UserResponse> result =
                userRepository
                        .findAll(specification, pageable)
                        .map(userMapper::toResponse);

        return PaginationResponse.from(result);
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public UserResponse getById(UUID id) {

        User user = userRepository
                .findWithRoleById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        return userMapper.toResponse(user);
    }
    @Transactional("tenantTransactionManager")
    public UserResponse changeRole(
            UUID userId,
            UUID roleId,
            UUID actorId,
            Set<String> actorPermissions
    ) {

        if (userId.equals(actorId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot change your own role"
            );
        }

        User user = userRepository.findOneById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        Role currentRole = user.getRole();

        if (currentRole.isSystem()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "System user role cannot be changed"
            );
        }

        Role newRole = roleRepository.findOneById(roleId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Role not found"
                        )
                );

        if (newRole.isSystem()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "System role cannot be assigned"
            );
        }

        validateRolePermissions(
                currentRole,
                actorPermissions
        );

        validateRolePermissions(
                newRole,
                actorPermissions
        );

        if (currentRole.getId().equals(newRole.getId())) {

            return userMapper.toResponse(user);
        }

        user.setRole(newRole);

        userRepository.flush();

        return userMapper.toResponse(user);
    }
    private void validateRolePermissions(
            Role role,
            Set<String> actorPermissions
    ) {

        boolean allowed = role.getPermissions()
                .stream()
                .map(Permission::getName)
                .allMatch(actorPermissions::contains);

        if (!allowed) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage a more privileged role"
            );
        }
    }
    @Transactional("tenantTransactionManager")
    public UserResponse updateStatus(
            UUID userId,
            UpdateUserStatusRequest request,
            UUID actorId,
            Set<String> actorPermissions
    ) {

        if (userId.equals(actorId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot change your own account status"
            );
        }

        User user = userRepository.findOneById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if (user.getRole().isSystem()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "System account status cannot be changed"
            );
        }

        validateRolePermissions(
                user.getRole(),
                actorPermissions
        );

        UserStatus currentStatus = user.getStatus();

        UserStatus newStatus = request.status();

        if ((currentStatus != UserStatus.ACTIVE
                && currentStatus != UserStatus.SUSPENDED)
                || (newStatus != UserStatus.ACTIVE
                && newStatus != UserStatus.SUSPENDED)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid account status transition"
            );
        }

        if (currentStatus == newStatus) {

            return userMapper.toResponse(user);
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        user.setStatus(newStatus);

        if (newStatus == UserStatus.SUSPENDED) {

            user.setSuspensionReason(
                    request.reason().strip()
            );

            user.setLastSuspendedAt(now);

            user.setSuspendedBy(actorId);
        }

        userRepository.flush();

        if (newStatus == UserStatus.SUSPENDED) {

            refreshTokenRepository.revokeAllByUserId(
                    userId,
                    now
            );
        }

        return userMapper.toResponse(user);
    }
}