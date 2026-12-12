package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;

public interface JpaRetrospectiveItemRepository extends JpaRepository<RetrospectiveItem, UUID> {
    Optional<RetrospectiveItem> findByIdAndRetrospectiveId(UUID itemId, UUID retrospectiveId);

    List<RetrospectiveItem> findByRetrospectiveIdAndDismissedFalseOrderByIdAsc(UUID retrospectiveId);

    List<RetrospectiveItem> findByRetrospectiveIdAndCategoryAndDismissedFalseOrderByIdAsc(
            UUID retrospectiveId, RetrospectiveItemCategory category);
}
