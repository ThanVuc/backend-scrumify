package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaRetrospectiveActionItemRepository;

@Repository
public class RetrospectiveActionItemRepositoryImpl implements RetrospectiveActionItemRepository {
    private final JpaRetrospectiveActionItemRepository jpaRepository;

    public RetrospectiveActionItemRepositoryImpl(JpaRetrospectiveActionItemRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RetrospectiveActionItem save(RetrospectiveActionItem actionItem) {
        return jpaRepository.save(actionItem);
    }

    @Override
    public Optional<RetrospectiveActionItem> findByIdAndRetrospectiveId(UUID actionItemId, UUID retrospectiveId) {
        return jpaRepository.findByIdAndRetrospectiveId(actionItemId, retrospectiveId);
    }

    @Override
    public Optional<RetrospectiveActionItem> findByIdAndProjectId(UUID actionItemId, UUID projectId) {
        return jpaRepository.findByIdAndProjectId(actionItemId, projectId);
    }

    @Override
    public List<RetrospectiveActionItem> findByRetrospectiveIdOrderByCreatedAtAsc(UUID retrospectiveId) {
        return jpaRepository.findByRetrospectiveIdOrderByCreatedAtAsc(retrospectiveId);
    }

    @Override
    public List<RetrospectiveActionItem> findByProjectIdOrderByCreatedAtAsc(UUID projectId) {
        return jpaRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
    }

    @Override
    public void delete(RetrospectiveActionItem actionItem) {
        jpaRepository.delete(actionItem);
    }

    @Override
    public void deleteByImprovementItemId(UUID improvementItemId) {
        jpaRepository.deleteByImprovementItemId(improvementItemId);
    }
}
