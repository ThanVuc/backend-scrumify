package com.scrumify.scrumify.application.scrum.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.epic.Epic;

public interface EpicRepository {
    Epic save(Epic epic);
    Optional<Epic> findById(UUID epicId);
    Optional<Epic> findActiveById(UUID epicId);
    Optional<Epic> findActiveByIdAndProjectId(UUID epicId, UUID projectId);
    List<Epic> findActiveByProjectId(UUID projectId, String search);
}
