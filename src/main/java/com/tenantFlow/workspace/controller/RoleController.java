package com.tenantFlow.workspace.controller;

import com.tenantFlow.security.principal.TenantUserDetails;
import com.tenantFlow.workspace.service.RoleService;
import com.tenantFlow.workspace.model.dto.request.CreateRoleRequest;
import com.tenantFlow.workspace.model.dto.response.RoleResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class RoleController {

    private final RoleService roleService;

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('roles.delete')")
    public void delete(

            @PathVariable UUID id,

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        roleService.delete(
                id,
                user.getRoleId(),
                getActorPermissions(user)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('roles.update')")
    public RoleResponse update(

            @PathVariable UUID id,

            @Valid @RequestBody CreateRoleRequest request,

            @AuthenticationPrincipal TenantUserDetails user

    ) {

        return roleService.update(
                id,
                request,
                user.getRoleId(),
                getActorPermissions(user)
        );
    }
    private Set<String> getActorPermissions(
            TenantUserDetails user
    ) {

        return user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('roles.view')")
    public List<RoleResponse> index() {

        return roleService.getAll();
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('roles.view')")
    public RoleResponse show(@PathVariable UUID id) {

        return roleService.getById(id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('roles.create')")
    public RoleResponse create(
            @Valid @RequestBody CreateRoleRequest request,
            @AuthenticationPrincipal TenantUserDetails user
    ) {

        return roleService.create(
                request,
                getActorPermissions(user)
        );
    }
}