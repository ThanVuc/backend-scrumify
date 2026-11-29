package com.scrumify.scrumify.api.dto.response.epic;

import java.time.Instant;
import java.util.UUID;

public record EpicResponse(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String description,
        UserSummary createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public record UserSummary(UUID id, String name) {
    }
}
