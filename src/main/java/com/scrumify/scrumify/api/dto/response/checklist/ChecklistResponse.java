package com.scrumify.scrumify.api.dto.response.checklist;

import java.time.Instant;
import java.util.UUID;

public record ChecklistResponse(
        UUID id,
        UUID taskId,
        String name,
        boolean isDone,
        Instant createdAt,
        Instant updatedAt) {
}
