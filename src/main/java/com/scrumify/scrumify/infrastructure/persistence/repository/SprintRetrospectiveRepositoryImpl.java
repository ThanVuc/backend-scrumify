package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaSprintRetrospectiveRepository;

@Repository
public class SprintRetrospectiveRepositoryImpl implements SprintRetrospectiveRepository {
    private final JpaSprintRetrospectiveRepository jpaRepository;

    public SprintRetrospectiveRepositoryImpl(JpaSprintRetrospectiveRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SprintRetrospective save(SprintRetrospective retrospective) {
        return jpaRepository.save(retrospective);
    }

    @Override
    public Optional<SprintRetrospective> findBySprintId(UUID sprintId) {
        return jpaRepository.findBySprintId(sprintId);
    }

    @Override
    public Optional<SprintRetrospective> findLatestCompletedBeforeSprint(UUID projectId, UUID excludeSprintId) {
        return jpaRepository.findCompletedSprintRetrospectivesBeforeSprint(
                projectId, excludeSprintId, PageRequest.of(0, 1))
                .stream()
                .findFirst();
    }

    @Override
    public boolean existsByProjectIdAndStatus(UUID projectId, RetrospectiveStatus status) {
        return jpaRepository.existsByProjectIdAndStatus(projectId, status);
    }
}
