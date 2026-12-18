package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.statistic.model.SprintCompletionSnapshotData;
import com.scrumify.scrumify.application.statistic.repository.SprintCompletionSnapshotRepository;
import com.scrumify.scrumify.domain.entity.statistic.SprintCompletionSnapshot;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaSprintCompletionSnapshotRepository;

@Repository
public class SprintCompletionSnapshotRepositoryImpl implements SprintCompletionSnapshotRepository {
    private final JpaSprintCompletionSnapshotRepository jpaRepository;

    public SprintCompletionSnapshotRepositoryImpl(JpaSprintCompletionSnapshotRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SprintCompletionSnapshot save(SprintCompletionSnapshot snapshot) {
        return jpaRepository.save(snapshot);
    }

    @Override
    public List<SprintCompletionSnapshotData> findBySprintIdIn(Collection<UUID> sprintIds) {
        if (sprintIds == null || sprintIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findBySprintIdIn(sprintIds).stream()
                .map(s -> new SprintCompletionSnapshotData(
                        s.getSprint().getId(),
                        s.getCommittedStoryPoints(),
                        s.getDeliveredStoryPoints(),
                        s.getCommittedPbisCount(),
                        s.getCompletedPbisCount(),
                        s.getTotalTasksCount(),
                        s.getCompletedTasksCount(),
                        s.getEstimatedHours(),
                        s.getLoggedHours()))
                .toList();
    }
}
