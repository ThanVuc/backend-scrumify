package com.scrumify.scrumify.api.dto.response.retrospective;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ActionItemResponse(
        UUID id,
        String title,
        String description,
        UserSummaryResponse assignee,
        LocalDate dueDate,
        String status,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt) {
}
