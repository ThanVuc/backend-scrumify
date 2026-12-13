package com.scrumify.scrumify.api.dto.response.dailynote;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record DailyNoteResponse(
        UUID id,
        UUID projectId,
        LocalDate noteDate,
        String whatWeDid,
        String whatsNext,
        long version,
        Instant createdAt,
        Instant updatedAt) {
}
