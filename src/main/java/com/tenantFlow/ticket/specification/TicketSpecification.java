package com.tenantFlow.ticket.specification;

import com.tenantFlow.ticket.model.entity.Ticket;
import com.tenantFlow.ticket.model.dto.request.TicketFilterRequest;
import com.tenantFlow.common.util.SearchUtils;
import com.tenantFlow.workspace.model.entity.DepartmentManager;
import com.tenantFlow.workspace.model.entity.TeamMember;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TicketSpecification {

    private TicketSpecification() {
    }

    public static Specification<Ticket> filters(
            TicketFilterRequest filter
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            if (filter.search() != null
                    && !filter.search().isBlank()) {

                predicates.add(
                        cb.like(
                                cb.lower(root.get("title")),
                                SearchUtils.containsPattern(
                                        filter.search()
                                ),
                                '!'
                        )
                );
            }

            if (filter.status() != null) {

                predicates.add(
                        cb.equal(
                                root.get("status"),
                                filter.status()
                        )
                );
            }

            if (filter.priority() != null) {

                predicates.add(
                        cb.equal(
                                root.get("priority"),
                                filter.priority()
                        )
                );
            }

            if (filter.teamId() != null) {

                predicates.add(
                        cb.equal(
                                root.get("team").get("id"),
                                filter.teamId()
                        )
                );
            }

            if (filter.departmentId() != null) {

                predicates.add(
                        cb.equal(
                                root.get("team")
                                        .get("department")
                                        .get("id"),
                                filter.departmentId()
                        )
                );
            }

            if (filter.assigneeId() != null) {

                predicates.add(
                        cb.equal(
                                root.get("assignee").get("id"),
                                filter.assigneeId()
                        )
                );
            }

            if (filter.requesterId() != null) {

                predicates.add(
                        cb.equal(
                                root.get("requester").get("id"),
                                filter.requesterId()
                        )
                );
            }

            if (filter.ticketNumber() != null) {

                predicates.add(
                        cb.equal(
                                root.get("ticketNumber"),
                                filter.ticketNumber()
                        )
                );
            }

            return cb.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }
    public static Specification<Ticket> visibleTo(
            UUID userId
    ) {

        return (root, query, cb) -> {

            // Requester relationship

            Predicate isRequester = cb.equal(
                    root.get("requester").get("id"),
                    userId
            );


            // Team membership relationship

            Subquery<Integer> memberQuery =
                    query.subquery(Integer.class);

            Root<TeamMember> member =
                    memberQuery.from(TeamMember.class);

            memberQuery.select(cb.literal(1));

            memberQuery.where(

                    cb.equal(
                            member.get("id").get("teamId"),
                            root.get("team").get("id")
                    ),

                    cb.equal(
                            member.get("id").get("userId"),
                            userId
                    )
            );


            // Department manager relationship

            Subquery<Integer> managerQuery =
                    query.subquery(Integer.class);

            Root<DepartmentManager> manager =
                    managerQuery.from(DepartmentManager.class);

            managerQuery.select(cb.literal(1));

            managerQuery.where(

                    cb.equal(
                            manager.get("id").get("departmentId"),
                            root.get("team")
                                    .get("department")
                                    .get("id")
                    ),

                    cb.equal(
                            manager.get("id").get("userId"),
                            userId
                    )
            );


            return cb.or(

                    isRequester,

                    cb.exists(memberQuery),

                    cb.exists(managerQuery)

            );
        };
    }
}