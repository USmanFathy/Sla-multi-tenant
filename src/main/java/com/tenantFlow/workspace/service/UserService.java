package com.tenantFlow.workspace.service;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.entity.User;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.model.mapper.UserMapper;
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

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;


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
}