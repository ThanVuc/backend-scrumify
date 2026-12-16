package com.scrumify.scrumify.application.dailynote.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;

public interface ProjectDailyNoteRepository {
    Optional<ProjectDailyNote> findByProjectIdAndNoteDate(UUID projectId, LocalDate noteDate);

    boolean existsByProjectId(UUID projectId);

    ProjectDailyNote saveAndFlush(ProjectDailyNote note);

    int updateWithVersion(
            UUID id,
            long expectedVersion,
            String whatWeDid,
            String whatsNext,
            Instant updatedAt);
}
