package com.scrumify.scrumify.api.dto.response.sprint;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SprintResponse(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String goal,
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Instant completedAt,
        UserSummary createdBy,
        Instant createdAt,
        Instant updatedAt) {

    public record UserSummary(UUID id, String name) {
    }
}
