package com.tenantFlow.workspace.model.entity;

import com.tenantFlow.workspace.model.enums.TeamMembershipRole;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "team_members")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TeamMember {

    @EmbeddedId
    private TeamMemberId id;

    @MapsId("teamId")
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "team_id",
            nullable = false
    )
    private Team team;

    @MapsId("userId")
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(
            name = "membership_role",
            nullable = false,
            length = 20
    )
    private TeamMembershipRole membershipRole;

    @Column(
            nullable = false,
            updatable = false
    )
    private LocalDateTime joinedAt;

    @Column(
            name = "added_by",
            updatable = false
    )
    private UUID addedBy;

    public TeamMember(
            Team team,
            User user,
            UUID addedBy
    ) {

        this.id = new TeamMemberId(
                team.getId(),
                user.getId()
        );

        this.team = team;

        this.user = user;

        this.addedBy = addedBy;

        this.membershipRole =
                TeamMembershipRole.MEMBER;

        this.joinedAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }
}