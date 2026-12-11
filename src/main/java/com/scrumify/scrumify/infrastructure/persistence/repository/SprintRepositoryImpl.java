package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaSprintRepository;

@Repository
public class SprintRepositoryImpl implements SprintRepository {
    private final JpaSprintRepository jpaSprintRepository;

    public SprintRepositoryImpl(JpaSprintRepository jpaSprintRepository) {
        this.jpaSprintRepository = jpaSprintRepository;
    }

    @Override
    public Sprint save(Sprint sprint) {
        return jpaSprintRepository.save(sprint);
    }

    @Override
    public Optional<Sprint> findActiveByProjectId(UUID projectId) {
        return jpaSprintRepository.findFirstByProjectIdAndStatus(projectId, SprintStatus.ACTIVE);
    }

    @Override
    public Optional<Sprint> findByIdAndProjectId(UUID sprintId, UUID projectId) {
        return jpaSprintRepository.findByIdAndProjectId(sprintId, projectId);
    }

    @Override
    public Optional<Sprint> findByIdAndProjectIdWithCreator(UUID sprintId, UUID projectId) {
        return jpaSprintRepository.findByIdAndProjectIdWithCreator(sprintId, projectId);
    }

    @Override
    public Optional<Sprint> findById(UUID sprintId) {
        return jpaSprintRepository.findByIdWithProject(sprintId);
    }

    @Override
    public List<Sprint> findByProjectIdWithFilters(UUID projectId, UUID pbiId, UUID epicId, String search) {
        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%" : "";
        return jpaSprintRepository.findByProjectIdWithFilters(projectId, pbiId, epicId, hasSearch, searchPattern);
    }

    @Override
    public boolean existsByProjectIdAndStatusIn(UUID projectId, Collection<SprintStatus> statuses) {
        return jpaSprintRepository.existsByProjectIdAndStatusIn(projectId, statuses);
    }

    @Override
    public List<Sprint> findByProjectIdAndStatusIn(UUID projectId, Collection<SprintStatus> statuses) {
        return jpaSprintRepository.findByProjectIdAndStatusInOrderByCreatedAtAsc(projectId, statuses);
    }
}
