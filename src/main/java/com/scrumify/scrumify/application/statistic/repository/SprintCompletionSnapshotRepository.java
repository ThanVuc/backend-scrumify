package com.scrumify.scrumify.application.statistic.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.statistic.model.SprintCompletionSnapshotData;
import com.scrumify.scrumify.domain.entity.statistic.SprintCompletionSnapshot;

public interface SprintCompletionSnapshotRepository {
    SprintCompletionSnapshot save(SprintCompletionSnapshot snapshot);

    List<SprintCompletionSnapshotData> findBySprintIdIn(Collection<UUID> sprintIds);
}
