package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scrumify.scrumify.domain.entity.statistic.SprintCompletionSnapshot;

public interface JpaSprintCompletionSnapshotRepository extends JpaRepository<SprintCompletionSnapshot, UUID> {
    List<SprintCompletionSnapshot> findBySprintIdIn(Collection<UUID> sprintIds);
}
