package com.scrumify.scrumify.application.dailynote.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;

public record DailyNoteResult(
        UUID id,
        UUID projectId,
        LocalDate noteDate,
        String whatWeDid,
        String whatsNext,
        long version,
        Instant createdAt,
        Instant updatedAt) {

    public static DailyNoteResult from(ProjectDailyNote note) {
        return new DailyNoteResult(
                note.getId(),
                note.getProject().getId(),
                note.getNoteDate(),
                note.getWhatWeDid(),
                note.getWhatsNext(),
                note.getVersion(),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }

    public static DailyNoteResult empty(UUID projectId, LocalDate noteDate) {
        return new DailyNoteResult(null, projectId, noteDate, "", "", 0L, null, null);
    }
}
