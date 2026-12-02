package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.domain.entity.epic.Epic;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaEpicRepository;

@Repository
public class EpicRepositoryImpl implements EpicRepository {
    private final JpaEpicRepository jpaEpicRepository;

    public EpicRepositoryImpl(JpaEpicRepository jpaEpicRepository) {
        this.jpaEpicRepository = jpaEpicRepository;
    }

    @Override
    public Epic save(Epic epic) {
        return jpaEpicRepository.save(epic);
    }

    @Override
    public Optional<Epic> findById(UUID epicId) {
        return jpaEpicRepository.findByIdWithProjectAndCreator(epicId);
    }

    @Override
    public Optional<Epic> findActiveById(UUID epicId) {
        return jpaEpicRepository.findActiveByIdWithProjectAndCreator(epicId);
    }

    @Override
    public Optional<Epic> findActiveByIdAndProjectId(UUID epicId, UUID projectId) {
        return jpaEpicRepository.findByIdAndProjectIdAndArchivedAtIsNull(epicId, projectId);
    }

    @Override
    public List<Epic> findActiveByProjectId(UUID projectId, String search) {
        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%" : "";
        return jpaEpicRepository.findActiveByProjectIdWithCreator(projectId, hasSearch, searchPattern);
    }
}
