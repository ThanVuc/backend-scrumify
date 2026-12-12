package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaRetrospectiveItemRepository;

@Repository
public class RetrospectiveItemRepositoryImpl implements RetrospectiveItemRepository {
    private final JpaRetrospectiveItemRepository jpaRepository;

    public RetrospectiveItemRepositoryImpl(JpaRetrospectiveItemRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RetrospectiveItem save(RetrospectiveItem item) {
        return jpaRepository.save(item);
    }

    @Override
    public List<RetrospectiveItem> saveAll(List<RetrospectiveItem> items) {
        return jpaRepository.saveAll(items);
    }

    @Override
    public Optional<RetrospectiveItem> findByIdAndRetrospectiveId(UUID itemId, UUID retrospectiveId) {
        return jpaRepository.findByIdAndRetrospectiveId(itemId, retrospectiveId);
    }

    @Override
    public List<RetrospectiveItem> findActiveByRetrospectiveIdOrderByIdAsc(UUID retrospectiveId) {
        return jpaRepository.findByRetrospectiveIdAndDismissedFalseOrderByIdAsc(retrospectiveId);
    }

    @Override
    public List<RetrospectiveItem> findActiveByRetrospectiveIdAndCategoryOrderByIdAsc(
            UUID retrospectiveId, RetrospectiveItemCategory category) {
        return jpaRepository.findByRetrospectiveIdAndCategoryAndDismissedFalseOrderByIdAsc(
                retrospectiveId, category);
    }
}
