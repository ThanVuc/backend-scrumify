package com.scrumify.scrumify.api.dto.response.dailycheckin;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record DailyCheckinResponse(
        UUID id,
        UUID userId,
        UUID sprintId,
        LocalDate checkinDate,
        LocalDate targetDate,
        String status,
        String noWorklogReason,
        String customReason,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt) {
}
