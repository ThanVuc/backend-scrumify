package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaProjectDailyNoteRepository;

@Repository
public class ProjectDailyNoteRepositoryImpl implements ProjectDailyNoteRepository {
    private final JpaProjectDailyNoteRepository jpaRepository;

    public ProjectDailyNoteRepositoryImpl(JpaProjectDailyNoteRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ProjectDailyNote> findByProjectIdAndNoteDate(UUID projectId, LocalDate noteDate) {
        return jpaRepository.findByProjectIdAndNoteDate(projectId, noteDate);
    }

    @Override
    public boolean existsByProjectId(UUID projectId) {
        return jpaRepository.existsByProjectId(projectId);
    }

    @Override
    public ProjectDailyNote saveAndFlush(ProjectDailyNote note) {
        return jpaRepository.saveAndFlush(note);
    }

    @Override
    public int updateWithVersion(
            UUID id,
            long expectedVersion,
            String whatWeDid,
            String whatsNext,
            Instant updatedAt) {
        return jpaRepository.updateWithVersion(id, expectedVersion, whatWeDid, whatsNext, updatedAt);
    }
}
