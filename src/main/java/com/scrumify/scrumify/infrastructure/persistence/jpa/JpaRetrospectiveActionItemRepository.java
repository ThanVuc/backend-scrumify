package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;

public interface JpaRetrospectiveActionItemRepository extends JpaRepository<RetrospectiveActionItem, UUID> {
    Optional<RetrospectiveActionItem> findByIdAndRetrospectiveId(UUID actionItemId, UUID retrospectiveId);

    @Query("""
            select a from RetrospectiveActionItem a
            join fetch a.assignee
            join fetch a.retrospective r
            where a.id = :actionItemId and r.project.id = :projectId
            """)
    Optional<RetrospectiveActionItem> findByIdAndProjectId(
            @Param("actionItemId") UUID actionItemId,
            @Param("projectId") UUID projectId);

    @Query("""
            select a from RetrospectiveActionItem a
            join fetch a.assignee
            join fetch a.improvementItem
            where a.retrospective.id = :retrospectiveId
            order by a.createdAt asc
            """)
    List<RetrospectiveActionItem> findByRetrospectiveIdOrderByCreatedAtAsc(
            @Param("retrospectiveId") UUID retrospectiveId);

    @Query("""
            select a from RetrospectiveActionItem a
            join fetch a.assignee
            join fetch a.improvementItem
            join fetch a.retrospective r
            join fetch r.sprint
            where r.project.id = :projectId
            order by a.createdAt asc
            """)
    List<RetrospectiveActionItem> findByProjectIdOrderByCreatedAtAsc(
            @Param("projectId") UUID projectId);

    @Modifying
    @Query("delete from RetrospectiveActionItem a where a.improvementItem.id = :improvementItemId")
    void deleteByImprovementItemId(@Param("improvementItemId") UUID improvementItemId);
}
