package com.tenantFlow.workspace.controller;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class UserController {

    private final UserService userService;


    @GetMapping
    @PreAuthorize("hasAuthority('users.view')")
    public PaginationResponse<UserResponse> index(

            @RequestParam(required = false)
            UserStatus status,

            @RequestParam(required = false)
            UUID roleId,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size

    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );

        return userService.getAll(
                status,
                roleId,
                search,
                pageable
        );
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('users.view')")
    public UserResponse show(
            @PathVariable UUID id
    ) {

        return userService.getById(id);
    }
}