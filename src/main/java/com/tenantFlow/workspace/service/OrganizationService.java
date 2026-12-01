package com.tenantFlow.workspace.service;

import com.tenantFlow.common.dto.LookupResponse;

import com.tenantFlow.pagination.PaginationResponse;

import com.tenantFlow.workspace.model.entity.Department;
import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import com.tenantFlow.workspace.model.projection.*;
import com.tenantFlow.workspace.model.dto.response.*;
import com.tenantFlow.workspace.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final DepartmentRepository departmentRepository;

    private final DepartmentManagerRepository
            departmentManagerRepository;

    private final TeamRepository teamRepository;

    private final TeamMemberRepository
            teamMemberRepository;


    @Transactional(
            value = "tenantTransactionManager",
            readOnly = true
    )
    public PaginationResponse<DepartmentHierarchyResponse>
    getHierarchy(Pageable pageable) {

        // Query 1
        Page<Department> departments =
                departmentRepository.findAll(pageable);

        if (departments.isEmpty()) {

            return PaginationResponse.from(
                    departments.map(department ->
                            new DepartmentHierarchyResponse(
                                    department.getId(),
                                    department.getName(),
                                    department.isActive(),
                                    List.of(),
                                    List.of()
                            )
                    )
            );
        }

        Set<UUID> departmentIds =
                departments.getContent()
                        .stream()
                        .map(Department::getId)
                        .collect(Collectors.toSet());


        // Query 2
        List<DepartmentManagerRow> managers =
                departmentManagerRepository
                        .findHierarchyManagers(departmentIds);


        // Query 3
        List<TeamHierarchyRow> teams =
                teamRepository
                        .findHierarchyTeams(departmentIds);


        // Query 4
        List<TeamMembershipCountRow> membershipCounts =
                teamMemberRepository
                        .countHierarchyMemberships(departmentIds);


        Map<UUID, List<LookupResponse>> managersByDepartment =
                groupManagers(managers);


        Map<UUID, List<TeamHierarchyRow>> teamsByDepartment =
                teams.stream()
                        .collect(
                                Collectors.groupingBy(
                                        TeamHierarchyRow::departmentId
                                )
                        );


        Map<UUID, Map<TeamMembershipRole, Long>> countsByTeam =
                groupMembershipCounts(membershipCounts);


        Page<DepartmentHierarchyResponse> result =
                departments.map(department -> {

                    UUID departmentId = department.getId();

                    List<LookupResponse> departmentManagers =
                            managersByDepartment.getOrDefault(
                                    departmentId,
                                    List.of()
                            );

                    List<TeamHierarchyResponse> departmentTeams =
                            teamsByDepartment
                                    .getOrDefault(
                                            departmentId,
                                            List.of()
                                    )
                                    .stream()
                                    .map(team ->
                                            buildTeamResponse(
                                                    team,
                                                    department.isActive(),
                                                    countsByTeam
                                            )
                                    )
                                    .toList();

                    return new DepartmentHierarchyResponse(
                            departmentId,
                            department.getName(),
                            department.isActive(),
                            departmentManagers,
                            departmentTeams
                    );
                });

        return PaginationResponse.from(result);
    }


    private Map<UUID, List<LookupResponse>> groupManagers(
            List<DepartmentManagerRow> managers
    ) {

        Map<UUID, List<LookupResponse>> result =
                new HashMap<>();

        for (DepartmentManagerRow manager : managers) {

            result.computeIfAbsent(
                            manager.departmentId(),
                            key -> new ArrayList<>()
                    )
                    .add(
                            new LookupResponse(
                                    manager.userId(),
                                    manager.name()
                            )
                    );
        }

        return result;
    }


    private Map<UUID, Map<TeamMembershipRole, Long>>
    groupMembershipCounts(
            List<TeamMembershipCountRow> rows
    ) {

        return rows.stream()
                .collect(
                        Collectors.groupingBy(
                                TeamMembershipCountRow::teamId,

                                Collectors.toMap(
                                        TeamMembershipCountRow::role,
                                        TeamMembershipCountRow::total
                                )
                        )
                );
    }


    private TeamHierarchyResponse buildTeamResponse(

            TeamHierarchyRow team,

            boolean departmentActive,

            Map<UUID, Map<TeamMembershipRole, Long>> countsByTeam

    ) {

        Map<TeamMembershipRole, Long> counts =
                countsByTeam.getOrDefault(
                        team.id(),
                        Map.of()
                );

        long members = counts.getOrDefault(
                TeamMembershipRole.MEMBER,
                0L
        );

        long leaders = counts.getOrDefault(
                TeamMembershipRole.LEADER,
                0L
        );

        return new TeamHierarchyResponse(
                team.id(),
                team.name(),
                team.active(),
                team.active() && departmentActive,
                members,
                leaders,
                members + leaders
        );
    }
}