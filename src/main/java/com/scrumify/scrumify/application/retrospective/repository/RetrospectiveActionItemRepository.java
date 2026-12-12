package com.scrumify.scrumify.application.retrospective.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;

public interface RetrospectiveActionItemRepository {
    RetrospectiveActionItem save(RetrospectiveActionItem actionItem);

    Optional<RetrospectiveActionItem> findByIdAndRetrospectiveId(UUID actionItemId, UUID retrospectiveId);

    Optional<RetrospectiveActionItem> findByIdAndProjectId(UUID actionItemId, UUID projectId);

    List<RetrospectiveActionItem> findByRetrospectiveIdOrderByCreatedAtAsc(UUID retrospectiveId);

    List<RetrospectiveActionItem> findByProjectIdOrderByCreatedAtAsc(UUID projectId);

    void delete(RetrospectiveActionItem actionItem);

    void deleteByImprovementItemId(UUID improvementItemId);
}
