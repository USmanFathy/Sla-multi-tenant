package com.tenantFlow.workspace.service;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.common.dto.UpdateActiveStatusRequest;
import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.workspace.model.entity.Department;
import com.tenantFlow.workspace.model.dto.request.CreateDepartmentRequest;
import com.tenantFlow.workspace.model.dto.request.UpdateDepartmentRequest;
import com.tenantFlow.workspace.model.dto.response.DepartmentResponse;
import com.tenantFlow.workspace.model.mapper.DepartmentMapper;
import com.tenantFlow.workspace.repository.DepartmentManagerRepository;
import com.tenantFlow.workspace.repository.DepartmentRepository;
import com.tenantFlow.workspace.repository.TeamRepository;
import com.tenantFlow.workspace.specification.DepartmentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    private final DepartmentMapper departmentMapper;

    private final TeamRepository teamRepository;
    private final DepartmentManagerRepository
            departmentManagerRepository;
    @Transactional("tenantTransactionManager")
    public DepartmentResponse create(
            CreateDepartmentRequest request
    ) {

        Department department =
                departmentMapper.toEntity(request);

        department.setActive(true);

        departmentRepository.saveAndFlush(department);

        return departmentMapper.toResponse(department);
    }


    @Transactional("tenantTransactionManager")
    public DepartmentResponse update(
            UUID id,
            UpdateDepartmentRequest request
    ) {

        Department department =
                departmentRepository.findOneById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Department not found"
                                )
                        );

        departmentMapper.updateEntity(
                request,
                department
        );

        departmentRepository.flush();

        return departmentMapper.toResponse(department);
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public DepartmentResponse getById(UUID id) {

        Department department =
                departmentRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Department not found"
                                )
                        );

        return departmentMapper.toResponse(department);
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<DepartmentResponse> getAll(
            String search,
            Boolean active,
            Pageable pageable
    ) {

        Specification<Department> specification =
                DepartmentSpecification.filter(
                        search,
                        active
                );

        Page<DepartmentResponse> result =
                departmentRepository
                        .findAll(specification, pageable)
                        .map(departmentMapper::toResponse);

        return PaginationResponse.from(result);
    }
    @Transactional("tenantTransactionManager")
    public DepartmentResponse updateStatus(
            UUID id,
            UpdateActiveStatusRequest request
    ) {

        Department department =
                departmentRepository.findOneById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Department not found"
                                )
                        );

        if (department.isActive() == request.active()) {

            return departmentMapper.toResponse(department);
        }

        department.setActive(request.active());

        departmentRepository.flush();

        return departmentMapper.toResponse(department);
    }
    @Transactional("tenantTransactionManager")
    public void delete(UUID id) {

        Department department =
                departmentRepository.findOneById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Department not found"
                                )
                        );

        if (teamRepository.existsByDepartment_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department has associated teams"
            );
        }

        if (departmentManagerRepository
                .existsById_DepartmentId(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department has associated managers"
            );
        }

        departmentRepository.delete(department);

        departmentRepository.flush();
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public List<LookupResponse> getLookup() {

        return departmentRepository.findActiveLookup();
    }
}