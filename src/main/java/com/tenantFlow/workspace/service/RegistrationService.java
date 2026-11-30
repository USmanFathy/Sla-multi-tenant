package com.tenantFlow.workspace.service;

import com.tenantFlow.storage.StorageService;
import com.tenantFlow.tenant.context.TenantContext;
import com.tenantFlow.validation.AvatarValidator;
import com.tenantFlow.workspace.model.dto.RegistrationVerificationDelivery;
import com.tenantFlow.workspace.model.dto.request.RegisterRequest;
import com.tenantFlow.workspace.model.entity.UserRegistrationRequest;
import com.tenantFlow.workspace.model.enums.RegistrationStatus;
import com.tenantFlow.workspace.model.mapper.RegistrationMapper;
import com.tenantFlow.workspace.repository.RegistrationRepository;
import com.tenantFlow.workspace.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final RegistrationRepository registrationRepository;

    private final UserRepository userRepository;

    private final RegistrationMapper registrationMapper;

    private final PasswordEncoder passwordEncoder;

    private final StorageService storageService;

    private final AvatarValidator avatarValidator;

    private final RegistrationVerificationService
            registrationVerificationService;

    @Transactional("tenantTransactionManager")
    public RegistrationVerificationDelivery register(
            RegisterRequest request
    ){

        validatePassword(request.getPassword());

        avatarValidator.validate(request.getAvatar());


        UserRegistrationRequest registration =
                registrationMapper.toEntity(request);

        registration.setStatus(
                RegistrationStatus.PENDING
        );

        registration.setPasswordHash(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        registrationRepository.saveAndFlush(registration);

        List<String> uploadedKeys = new ArrayList<>();

        registerFileRollback(uploadedKeys);

        if (request.getAvatar() != null
                && !request.getAvatar().isEmpty()) {

            String directory =
                    "registration-avatars/"
                            + TenantContext.getTenantId()
                            + "/"
                            + registration.getId();

            String avatarKey = storageService.upload(
                    request.getAvatar(),
                    directory
            );

            uploadedKeys.add(avatarKey);

            registration.setAvatarKey(avatarKey);

        }
        String verificationToken =
                registrationVerificationService.generateToken(
                        registration
                );

        return new RegistrationVerificationDelivery(
                registration.getEmail(),
                verificationToken
        );
    }

    private void validatePassword(String password) {

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds BCrypt byte limit"
            );
        }
    }


    private void registerFileRollback(
            List<String> uploadedKeys
    ) {

        TransactionSynchronizationManager
                .registerSynchronization(

                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status != STATUS_ROLLED_BACK) {
                                    return;
                                }

                                for (String key : uploadedKeys) {

                                    try {

                                        storageService.delete(key);

                                    } catch (RuntimeException e) {

                                        log.error(
                                                "Failed to clean up registration avatar",
                                                e
                                        );
                                    }
                                }
                            }
                        }
                );
    }
}