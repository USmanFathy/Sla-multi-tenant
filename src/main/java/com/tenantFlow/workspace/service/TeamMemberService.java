package com.tenantFlow.workspace.service;

import com.tenantFlow.common.dto.AssignUsersRequest;
import com.tenantFlow.common.dto.BulkAssignmentResponse;
import com.tenantFlow.workspace.model.dto.request.UpdateTeamMemberRoleRequest;
import com.tenantFlow.workspace.model.dto.response.TeamMemberResponse;
import com.tenantFlow.workspace.model.entity.*;
import com.tenantFlow.workspace.model.enums.TeamMembershipRole;
import com.tenantFlow.workspace.model.enums.UserStatus;

import com.tenantFlow.workspace.model.mapper.TeamMemberMapper;
import com.tenantFlow.workspace.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamMemberService {

    private final TeamRepository teamRepository;

    private final UserRepository userRepository;

    private final DepartmentRepository departmentRepository;

    private final TeamMemberRepository teamMemberRepository;
    private final TeamMemberMapper teamMemberMapper;

    @PersistenceContext(unitName = "tenant")
    private EntityManager entityManager;


    @Transactional("tenantTransactionManager")
    public BulkAssignmentResponse addMembers(
            UUID teamId,
            AssignUsersRequest request,
            UUID actorId
    ) {

        Team team = getAvailableTeamForUpdate(teamId);

        Set<UUID> requestedIds = request.userIds();

        Set<UUID> existingIds =
                teamMemberRepository.findExistingMemberIds(
                        teamId,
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
                    "All new members must be active"
            );
        }

        for (User user : users) {

            TeamMember member = new TeamMember(
                    team,
                    user,
                    actorId
            );

            entityManager.persist(member);
        }

        teamMemberRepository.flush();

        return new BulkAssignmentResponse(
                requestedIds.size(),
                newIds.size(),
                existingIds.size()
        );
    }


    private Team getAvailableTeamForUpdate(UUID teamId) {

        Team team = teamRepository.findOneById(teamId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team not found"
                        )
                );

        Department department = departmentRepository
                .findOneById(
                        team.getDepartment().getId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department not found"
                        )
                );

        if (!team.isActive() || !department.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team is unavailable"
            );
        }

        return team;
    }
    @Transactional("tenantTransactionManager")
    public TeamMemberResponse updateRole(
            UUID teamId,
            UUID userId,
            UpdateTeamMemberRoleRequest request
    ) {

        Team team = teamRepository.findOneById(teamId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team not found"
                        )
                );

        TeamMemberId id =
                new TeamMemberId(teamId, userId);

        TeamMember member =
                teamMemberRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Team member not found"
                                )
                        );

        TeamMembershipRole newRole =
                request.membershipRole();

        if (member.getMembershipRole() == newRole) {

            return teamMemberMapper.toResponse(member);
        }

        if (newRole == TeamMembershipRole.LEADER) {

            Department department = departmentRepository
                    .findOneById(
                            team.getDepartment().getId()
                    )
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Department not found"
                            )
                    );

            if (!team.isActive() || !department.isActive()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Team is unavailable"
                );
            }

            User user = userRepository.findOneById(userId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found"
                            )
                    );

            if (user.getStatus() != UserStatus.ACTIVE) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Only active users can become leaders"
                );
            }
        }

        member.setMembershipRole(newRole);

        teamMemberRepository.flush();

        return teamMemberMapper.toResponse(member);
    }
}