package com.tenantFlow.workspace.repository;

import com.tenantFlow.workspace.model.entity.TeamMember;
import com.tenantFlow.workspace.model.entity.TeamMemberId;
import com.tenantFlow.workspace.model.enums.TeamMembershipRole;
import com.tenantFlow.workspace.model.projection.TeamMembershipCountRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, TeamMemberId> {

    boolean existsById_TeamId(UUID teamId);

    boolean existsById_UserId(UUID userId);

    @EntityGraph(attributePaths = "user")
    Page<TeamMember> findAllById_TeamId(
            UUID teamId,
            Pageable pageable
    );
    @Query("""
    SELECT m.id.userId
    FROM TeamMember m
    WHERE m.id.teamId = :teamId
    AND m.id.userId IN :userIds
    """)
    Set<UUID> findExistingMemberIds(

            @Param("teamId")
            UUID teamId,

            @Param("userIds")
            Set<UUID> userIds
    );
    @Query("""
    SELECT new com.tenantFlow.workspace.model.projection.TeamMembershipCountRow(
        m.id.teamId,
        m.membershipRole,
        COUNT(m)
    )
    FROM TeamMember m
    JOIN m.team t
    WHERE t.department.id IN :departmentIds
    GROUP BY m.id.teamId, m.membershipRole
    """)
    List<TeamMembershipCountRow> countHierarchyMemberships(

            @Param("departmentIds")
            Set<UUID> departmentIds
    );
    boolean existsById_TeamIdAndId_UserIdAndMembershipRole(

            UUID teamId,

            UUID userId,

            TeamMembershipRole membershipRole

    );
    boolean existsById_TeamIdAndId_UserId(
            UUID teamId,
            UUID userId
    );
}