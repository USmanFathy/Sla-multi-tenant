package com.tenantFlow.workspace.controller;

import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.model.dto.request.ChangeUserRoleRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateUserStatusRequest;
import com.tenantFlow.workspace.model.dto.response.UserResponse;
import com.tenantFlow.workspace.model.enums.UserStatus;
import com.tenantFlow.workspace.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('users.suspend')")
    public UserResponse updateStatus(

            @PathVariable UUID id,

            @Valid @RequestBody UpdateUserStatusRequest request,

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        Set<String> actorPermissions =
                user.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet());

        return userService.updateStatus(
                id,
                request,
                user.getId(),
                actorPermissions
        );
    }
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasAuthority('users.update')")
    public UserResponse changeRole(

            @PathVariable UUID id,

            @Valid @RequestBody ChangeUserRoleRequest request,

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        Set<String> actorPermissions =
                user.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet());

        return userService.changeRole(
                id,
                request.roleId(),
                user.getId(),
                actorPermissions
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