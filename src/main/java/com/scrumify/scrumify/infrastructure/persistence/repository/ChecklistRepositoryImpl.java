package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.domain.entity.checklist.Checklist;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaChecklistRepository;

@Repository
public class ChecklistRepositoryImpl implements ChecklistRepository {
    private final JpaChecklistRepository jpaChecklistRepository;

    public ChecklistRepositoryImpl(JpaChecklistRepository jpaChecklistRepository) {
        this.jpaChecklistRepository = jpaChecklistRepository;
    }

    @Override
    public Checklist save(Checklist checklist) {
        return jpaChecklistRepository.save(checklist);
    }

    @Override
    public Optional<Checklist> findById(UUID checklistId) {
        return jpaChecklistRepository.findByIdWithTaskAndProject(checklistId);
    }

    @Override
    public List<Checklist> findByTaskIdOrderByCreatedAtAsc(UUID taskId) {
        return jpaChecklistRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
    }

    @Override
    public void delete(Checklist checklist) {
        jpaChecklistRepository.delete(checklist);
    }
}
