package com.scrumify.scrumify.application.retrospective.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;

public interface RetrospectiveItemRepository {
    RetrospectiveItem save(RetrospectiveItem item);

    List<RetrospectiveItem> saveAll(List<RetrospectiveItem> items);

    Optional<RetrospectiveItem> findByIdAndRetrospectiveId(UUID itemId, UUID retrospectiveId);

    List<RetrospectiveItem> findActiveByRetrospectiveIdOrderByIdAsc(UUID retrospectiveId);

    List<RetrospectiveItem> findActiveByRetrospectiveIdAndCategoryOrderByIdAsc(
            UUID retrospectiveId, RetrospectiveItemCategory category);
}
