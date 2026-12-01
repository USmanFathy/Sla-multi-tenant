package com.tenantFlow.workspace.service;

import com.tenantFlow.common.dto.LookupResponse;
import com.tenantFlow.common.dto.UpdateActiveStatusRequest;
import com.tenantFlow.pagination.PaginationResponse;
import com.tenantFlow.ticket.repository.TicketRepository;
import com.tenantFlow.workspace.model.entity.Team;
import com.tenantFlow.workspace.model.entity.Department;

import com.tenantFlow.workspace.model.dto.request.*;
import com.tenantFlow.workspace.model.dto.response.TeamResponse;

import com.tenantFlow.workspace.model.mapper.TeamMapper;
import com.tenantFlow.workspace.repository.TeamMemberRepository;
import com.tenantFlow.workspace.repository.TeamRepository;
import com.tenantFlow.workspace.repository.DepartmentRepository;
import com.tenantFlow.workspace.specification.TeamSpecification;
import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.validation.BindException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    private final DepartmentRepository departmentRepository;
    private final TicketRepository ticketRepository;
    private final TeamMapper teamMapper;

    private final Validator validator;
    private final TeamMemberRepository teamMemberRepository;

    @Transactional("tenantTransactionManager")
    public TeamResponse create(CreateTeamRequest request) {

        Department department =
                getActiveDepartmentForUpdate(
                        request.departmentId()
                );

        Team team = teamMapper.toEntity(request);

        team.setDepartment(department);

        team.setActive(true);

        try {

            team = teamRepository.saveAndFlush(team);

        } catch (DataIntegrityViolationException e) {

            throw translateIntegrityException(e);
        }

        return teamMapper.toResponse(team);
    }


    @Transactional(
            value = "tenantTransactionManager",
            rollbackFor = BindException.class
    )
    public TeamResponse update(
            UUID id,
            UpdateTeamRequest request
    ) throws BindException {

        Team team = getTeamForUpdate(id);

        request.setId(team.getId());

        request.setDepartmentId(
                team.getDepartment().getId()
        );

        validateRequest(request);

        teamMapper.updateEntity(request, team);

        flushTeam();

        return teamMapper.toResponse(team);
    }


    @Transactional("tenantTransactionManager")
    public TeamResponse changeDepartment(
            UUID id,
            ChangeTeamDepartmentRequest request
    ) {

        Team team = getTeamForUpdate(id);

        if (team.getDepartment().getId()
                .equals(request.departmentId())) {

            return teamMapper.toResponse(team);
        }

        Department newDepartment =
                getActiveDepartmentForUpdate(
                        request.departmentId()
                );

        boolean exists =
                teamRepository.existsByDepartment_IdAndName(
                        newDepartment.getId(),
                        team.getName()
                );

        if (exists) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team name already exists in target department"
            );
        }

        team.setDepartment(newDepartment);

        flushTeam();

        return teamMapper.toResponse(team);
    }


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public TeamResponse getById(UUID id) {

        Team team = teamRepository
                .findWithDepartmentById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team not found"
                        )
                );

        return teamMapper.toResponse(team);
    }


    private Team getTeamForUpdate(UUID id) {

        return teamRepository.findOneById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team not found"
                        )
                );
    }


    private Department getActiveDepartmentForUpdate(
            UUID id
    ) {

        Department department = departmentRepository
                .findOneById(id)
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

        return department;
    }


    private void validateRequest(
            UpdateTeamRequest request
    ) throws BindException {

        BeanPropertyBindingResult errors =
                new BeanPropertyBindingResult(
                        request,
                        "updateTeamRequest"
                );

        new SpringValidatorAdapter(validator)
                .validate(request, errors);

        if (errors.hasErrors()) {

            throw new BindException(errors);
        }
    }


    private void flushTeam() {

        try {

            teamRepository.flush();

        } catch (DataIntegrityViolationException e) {

            throw translateIntegrityException(e);
        }
    }


    private RuntimeException translateIntegrityException(
            DataIntegrityViolationException e
    ) {

        Throwable cause = e.getMostSpecificCause();

        if (cause instanceof SQLException sql
                && sql.getErrorCode() == 1062) {

            return new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team conflicts with an existing record",
                    e
            );
        }

        return e;
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<TeamResponse> getAll(
            String search,
            UUID departmentId,
            Boolean active,
            Boolean available,
            Pageable pageable
    ) {

        Specification<Team> specification =
                TeamSpecification.filter(
                        search,
                        departmentId,
                        active,
                        available
                );

        Page<TeamResponse> result =
                teamRepository
                        .findAll(specification, pageable)
                        .map(teamMapper::toResponse);

        return PaginationResponse.from(result);
    }
    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public List<LookupResponse> getLookup(
            UUID departmentId
    ) {

        return teamRepository.findAvailableLookup(
                departmentId
        );
    }
    @Transactional("tenantTransactionManager")
    public TeamResponse updateStatus(
            UUID id,
            UpdateActiveStatusRequest request
    ) {

        Team team = getTeamForUpdate(id);

        if (team.isActive() == request.active()) {

            return teamMapper.toResponse(team);
        }

        team.setActive(request.active());

        teamRepository.flush();

        return teamMapper.toResponse(team);
    }
    @Transactional("tenantTransactionManager")
    public void delete(UUID id) {

        Team team = getTeamForUpdate(id);

        if (teamMemberRepository.existsById_TeamId(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team has associated members"
            );
        }
        if (ticketRepository.existsByTeam_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team has associated tickets"
            );
        }
        teamRepository.delete(team);

        teamRepository.flush();
    }
}