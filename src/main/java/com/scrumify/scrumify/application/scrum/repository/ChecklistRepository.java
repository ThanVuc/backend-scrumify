package com.scrumify.scrumify.application.scrum.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.checklist.Checklist;

public interface ChecklistRepository {
    Checklist save(Checklist checklist);
    Optional<Checklist> findById(UUID checklistId);
    List<Checklist> findByTaskIdOrderByCreatedAtAsc(UUID taskId);
    void delete(Checklist checklist);
}
