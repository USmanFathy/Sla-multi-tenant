package com.tenantFlow.workspace.controller;

import com.tenantFlow.workspace.service.PermissionService;
import com.tenantFlow.workspace.model.dto.response.PermissionResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/permissions")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @PreAuthorize("hasAuthority('permissions.view')")
    public List<PermissionResponse> index() {

        return permissionService.getAll();
    }
}