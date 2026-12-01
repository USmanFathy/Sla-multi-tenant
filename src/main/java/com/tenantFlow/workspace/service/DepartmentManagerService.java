package com.tenantFlow.workspace.service;

import com.tenantFlow.common.dto.*;
import com.tenantFlow.common.util.SearchUtils;
import com.tenantFlow.workspace.model.entity.*;
import com.tenantFlow.workspace.model.enums.UserStatus;

import com.tenantFlow.workspace.model.mapper.DepartmentManagerMapper;

import com.tenantFlow.workspace.model.dto.response.DepartmentManagerResponse;

import com.tenantFlow.workspace.repository.*;

import com.tenantFlow.pagination.PaginationResponse;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DepartmentManagerService {

    private final DepartmentRepository departmentRepository;

    private final UserRepository userRepository;

    private final DepartmentManagerRepository
            departmentManagerRepository;

    private final DepartmentManagerMapper
            departmentManagerMapper;

    @PersistenceContext(unitName = "tenant")
    private EntityManager entityManager;


    @Transactional("tenantTransactionManager")
    public BulkAssignmentResponse assignManagers(
            UUID departmentId,
            AssignUsersRequest request,
            UUID actorId
    ) {

        Department department =
                getDepartmentForUpdate(departmentId);

        if (!department.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department is inactive"
            );
        }

        Set<UUID> requestedIds = request.userIds();

        Set<UUID> existingIds =
                departmentManagerRepository
                        .findExistingManagerIds(
                                departmentId,
                                requestedIds
                        );

        Set<UUID> newIds =
                new HashSet<>(requestedIds);

        newIds.removeAll(existingIds);

        if (newIds.isEmpty()) {

            return new BulkAssignmentResponse(
                    requestedIds.size(),
                    0,
                    existingIds.size()
            );
        }

        List<User> users =
                userRepository.findAllByIdsForUpdate(
                        newIds
                );

        if (users.size() != newIds.size()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more users were not found"
            );
        }

        boolean allActive = users.stream()
                .allMatch(user ->
                        user.getStatus() == UserStatus.ACTIVE
                );

        if (!allActive) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "All new managers must be active"
            );
        }

        for (User user : users) {

            DepartmentManager manager =
                    new DepartmentManager(
                            department,
                            user,
                            actorId
                    );

            entityManager.persist(manager);
        }

        departmentManagerRepository.flush();

        return new BulkAssignmentResponse(
                requestedIds.size(),
                newIds.size(),
                existingIds.size()
        );
    }


    @Transactional("tenantTransactionManager")
    public void removeManager(
            UUID departmentId,
            UUID userId
    ) {

        getDepartmentForUpdate(departmentId);

        DepartmentManagerId id =
                new DepartmentManagerId(
                        departmentId,
                        userId
                );

        DepartmentManager manager =
                departmentManagerRepository
                        .findById(id)
                        .orElse(null);

        if (manager == null) {
            return;
        }

        departmentManagerRepository.delete(manager);

        departmentManagerRepository.flush();
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<DepartmentManagerResponse>
    getManagers(
            UUID departmentId,
            Pageable pageable
    ) {

        if (!departmentRepository.existsById(departmentId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Department not found"
            );
        }

        return PaginationResponse.from(

                departmentManagerRepository
                        .findAllById_DepartmentId(
                                departmentId,
                                pageable
                        )
                        .map(
                                departmentManagerMapper
                                        ::toResponse
                        )
        );
    }


    private Department getDepartmentForUpdate(
            UUID departmentId
    ) {

        return departmentRepository
                .findOneById(departmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"
                        )
                );
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<LookupResponse>
    getAvailableManagers(

            UUID departmentId,

            String search,

            Pageable pageable

    ) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"
                        )
                );

        if (!department.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department is inactive"
            );
        }

        String pattern =
                SearchUtils.containsPattern(search);

        return PaginationResponse.from(

                userRepository.findAvailableManagers(
                        departmentId,
                        UserStatus.ACTIVE,
                        pattern,
                        pageable
                )
        );
    }
}