package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.entity.Role;
import com.tenantFlow.workspace.model.entity.Permission;
import com.tenantFlow.workspace.model.dto.request.CreateRoleRequest;
import com.tenantFlow.workspace.model.dto.response.RoleResponse;
import com.tenantFlow.workspace.model.mapper.RoleMapper;
import com.tenantFlow.workspace.repository.RoleRepository;
import com.tenantFlow.workspace.repository.PermissionRepository;
import com.tenantFlow.workspace.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;

    private final RoleMapper roleMapper;


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public List<RoleResponse> getAll() {

        return roleMapper.toResponseList(
                roleRepository.findAllByOrderByNameAsc()
        );
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public RoleResponse getById(UUID id) {

        Role role = roleRepository
                .findWithPermissionsById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Role not found"
                        )
                );

        return roleMapper.toResponse(role);
    }


    @Transactional("tenantTransactionManager")
    public RoleResponse create(
            CreateRoleRequest request,
            Set<String> actorPermissions
    ) {

        String name = normalizeName(request.name());

        if (roleRepository.existsByName(name)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role already exists"
            );
        }

        Set<Permission> permissions = resolvePermissions(
                request.permissions(),
                actorPermissions
        );

        Role role = roleMapper.toEntity(request);

        role.setName(name);

        role.setSystem(false);

        role.setPermissions(permissions);

        return roleMapper.toResponse(
                roleRepository.save(role)
        );
    }
    private Set<Permission> resolvePermissions(
            Set<String> requestedPermissions,
            Set<String> actorPermissions
    ) {

        List<Permission> permissions =
                permissionRepository.findAllByNameIn(
                        requestedPermissions
                );

        Set<String> resolvedNames = permissions.stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());

        if (!resolvedNames.equals(requestedPermissions)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid permissions"
            );
        }

        if (!actorPermissions.containsAll(resolvedNames)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot grant permissions you do not have"
            );
        }

        return new HashSet<>(permissions);
    }

    @Transactional("tenantTransactionManager")
    public RoleResponse update(
            UUID id,
            CreateRoleRequest request,
            UUID actorRoleId,
            Set<String> actorPermissions
    ) {

        Role role = roleRepository.findOneById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Role not found"
                        )
                );

        validateRoleManagement(
                role,
                actorRoleId,
                actorPermissions
        );

        String name = normalizeName(request.name());

        if (roleRepository.existsByNameAndIdNot(name, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role already exists"
            );
        }

        Set<Permission> permissions = resolvePermissions(
                request.permissions(),
                actorPermissions
        );

        roleMapper.updateEntity(request, role);

        role.setName(name);

        role.getPermissions().clear();

        role.getPermissions().addAll(permissions);

        return roleMapper.toResponse(role);
    }
    private void validateRoleManagement(
            Role role,
            UUID actorRoleId,
            Set<String> actorPermissions
    ) {

        if (role.isSystem()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "System roles cannot be modified"
            );
        }

        if (role.getId().equals(actorRoleId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage your own role"
            );
        }

        Set<String> rolePermissions =
                role.getPermissions()
                        .stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet());

        if (!actorPermissions.containsAll(rolePermissions)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage a more privileged role"
            );
        }
    }
    private String normalizeName(String name) {

        String normalized = name
                .strip()
                .toUpperCase(Locale.ROOT);

        if (normalized.isBlank() ||
                normalized.length() > 100 ||
                "OWNER".equals(normalized)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid or reserved role name"
            );
        }

        return normalized;
    }
    @Transactional("tenantTransactionManager")
    public void delete(
            UUID id,
            UUID actorRoleId,
            Set<String> actorPermissions
    ) {

        Role role = roleRepository.findOneById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Role not found"
                        )
                );

        validateRoleManagement(
                role,
                actorRoleId,
                actorPermissions
        );

        if (userRepository.existsByRole_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role is assigned to users"
            );
        }

        roleRepository.delete(role);
    }
}