package com.tenantFlow.workspace.service;

import com.tenantFlow.storage.StorageService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.validation.AvatarValidator;
import com.tenantFlow.workspace.model.dto.request.ChangePasswordRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateProfileRequest;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.model.mapper.UserMapper;
import com.tenantFlow.workspace.repository.RefreshTokenRepository;
import com.tenantFlow.workspace.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final StorageService storageService;

    private final AvatarValidator avatarValidator;

    private final PasswordEncoder passwordEncoder;

    private final RefreshTokenRepository refreshTokenRepository;
    @Transactional("tenantTransactionManager")
    public UserResponse updateProfile(
            UUID userId,
            UpdateProfileRequest request
    ) {

        User user = getActiveUserForUpdate(userId);


        if (request.username() != null

                && userRepository.existsByUsernameAndIdNot(
                request.username(),
                userId
        )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        userMapper.updateProfile(request, user);

        userRepository.flush();

        return userMapper.toResponse(user);
    }
    @Transactional("tenantTransactionManager")
    public UserResponse updateAvatar(
            UUID userId,
            MultipartFile avatar
    ) {

        if (avatar == null || avatar.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Avatar is required"
            );
        }

        avatarValidator.validate(avatar);

        User user = getActiveUserForUpdate(userId);

        String oldKey = user.getAvatarKey();

        String directory = "user-avatars/"
                + TenantContext.getTenantId()
                + "/"
                + user.getId();

        String newKey = storageService.upload(
                avatar,
                directory
        );

        registerAvatarSynchronization(
                oldKey,
                newKey
        );

        user.setAvatarKey(newKey);

        userRepository.flush();

        return userMapper.toResponse(user);
    }
    private User getActiveUserForUpdate(UUID userId) {

        User user = userRepository.findOneById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not active"
            );
        }

        return user;
    }
    private void registerAvatarSynchronization(
            String oldKey,
            String newKey
    ) {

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
    }
    private void safeDelete(String key) {

        if (key == null || key.isBlank()) {
            return;
        }

        try {

            storageService.delete(key);

        } catch (RuntimeException e) {

            log.error(
                    "Failed to delete avatar: {}",
                    key,
                    e
            );
        }
    }
    @Transactional("tenantTransactionManager")
    public void deleteAvatar(UUID userId) {

        User user = getActiveUserForUpdate(userId);

        String oldKey = user.getAvatarKey();

        if (oldKey == null || oldKey.isBlank()) {
            return;
        }

        registerAvatarSynchronization(
                oldKey,
                null
        );

        user.setAvatarKey(null);

        userRepository.flush();
    }
    @Transactional("tenantTransactionManager")
    public void changePassword(
            UUID userId,
            ChangePasswordRequest request
    ) {

        validatePasswordLength(request.currentPassword());

        validatePasswordLength(request.newPassword());

        User user = getActiveUserForUpdate(userId);

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPassword()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPassword()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different"
            );
        }

        user.setPassword(
                passwordEncoder.encode(
                        request.newPassword()
                )
        );

        refreshTokenRepository.revokeAllByUserId(
                userId,
                LocalDateTime.now(ZoneOffset.UTC)
        );
    }
    private void validatePasswordLength(String password) {

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds BCrypt byte limit"
            );
        }
    }
}