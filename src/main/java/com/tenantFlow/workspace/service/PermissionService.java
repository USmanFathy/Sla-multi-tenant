package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.dto.response.PermissionResponse;
import com.tenantFlow.workspace.model.mapper.PermissionMapper;
import com.tenantFlow.workspace.repository.PermissionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

    private final PermissionMapper permissionMapper;

    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public List<PermissionResponse> getAll() {

        return permissionMapper.toResponseList(
                permissionRepository.findAllByOrderByNameAsc()
        );
    }
}