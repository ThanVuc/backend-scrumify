package com.scrumify.scrumify.application.scrum.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

public interface SprintRepository {
    Sprint save(Sprint sprint);
    Optional<Sprint> findActiveByProjectId(UUID projectId);
    Optional<Sprint> findByIdAndProjectId(UUID sprintId, UUID projectId);
    Optional<Sprint> findByIdAndProjectIdWithCreator(UUID sprintId, UUID projectId);
    Optional<Sprint> findById(UUID sprintId);
    List<Sprint> findByProjectIdWithFilters(UUID projectId, UUID pbiId, UUID epicId, String search);
    boolean existsByProjectIdAndStatusIn(UUID projectId, Collection<SprintStatus> statuses);
    List<Sprint> findByProjectIdAndStatusIn(UUID projectId, Collection<SprintStatus> statuses);
}
