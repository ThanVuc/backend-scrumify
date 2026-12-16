package com.scrumify.scrumify.application.retrospective.repository;

import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;

public interface SprintRetrospectiveRepository {
    SprintRetrospective save(SprintRetrospective retrospective);

    Optional<SprintRetrospective> findBySprintId(UUID sprintId);

    Optional<SprintRetrospective> findLatestCompletedBeforeSprint(UUID projectId, UUID excludeSprintId);

    boolean existsByProjectIdAndStatus(UUID projectId, RetrospectiveStatus status);
}
