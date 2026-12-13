package com.scrumify.scrumify.api.mapper;

import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.dailynote.UpsertDailyNoteRequest;
import com.scrumify.scrumify.api.dto.response.dailynote.DailyNoteResponse;
import com.scrumify.scrumify.application.dailynote.command.upsertdailynote.UpsertDailyNoteCommand;
import com.scrumify.scrumify.application.dailynote.model.DailyNoteResult;
import com.scrumify.scrumify.application.dailynote.query.getdailynote.GetDailyNoteQuery;

public final class DailyNoteMapper {
    private DailyNoteMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static GetDailyNoteQuery toGetQuery(UUID projectId, LocalDate noteDate) {
        return new GetDailyNoteQuery(projectId, noteDate);
    }

    public static UpsertDailyNoteCommand toUpsertCommand(
            UUID projectId, LocalDate noteDate, UpsertDailyNoteRequest request) {
        return new UpsertDailyNoteCommand(
                projectId,
                noteDate,
                request.whatWeDid(),
                request.whatsNext(),
                request.version());
    }

    public static DailyNoteResponse toResponse(DailyNoteResult result) {
        return new DailyNoteResponse(
                result.id(),
                result.projectId(),
                result.noteDate(),
                result.whatWeDid(),
                result.whatsNext(),
                result.version(),
                result.createdAt(),
                result.updatedAt());
    }
}
