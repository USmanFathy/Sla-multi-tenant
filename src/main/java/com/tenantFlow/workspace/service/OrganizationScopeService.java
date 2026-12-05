package com.tenantFlow.workspace.service;

import com.tenantFlow.workspace.model.entity.Team;

import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import com.tenantFlow.workspace.repository.TeamMemberRepository;
import com.tenantFlow.workspace.repository.DepartmentManagerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationScopeService {

    private final TeamMemberRepository
            teamMemberRepository;

    private final DepartmentManagerRepository
            departmentManagerRepository;


    public boolean isTeamLeader(
            UUID userId,
            UUID teamId
    ) {

        return teamMemberRepository
                .existsById_TeamIdAndId_UserIdAndMembershipRole(
                        teamId,
                        userId,
                        TeamMembershipRole.LEADER
                );
    }


    public boolean isDepartmentManager(
            UUID userId,
            UUID departmentId
    ) {

        return departmentManagerRepository
                .existsById_DepartmentIdAndId_UserId(
                        departmentId,
                        userId
                );
    }


    public boolean canManageTeam(
            UUID userId,
            Team team
    ) {

        return isTeamLeader(
                userId,
                team.getId()
        )

                ||

                isDepartmentManager(
                        userId,
                        team.getDepartment().getId()
                );
    }
    public boolean isTeamMember(
            UUID userId,
            UUID teamId
    ) {

        return teamMemberRepository
                .existsById_TeamIdAndId_UserId(
                        teamId,
                        userId
                );
    }
}