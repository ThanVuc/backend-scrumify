package com.scrumify.scrumify.api.dto.response.sprint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SprintPbiResponse(
        UUID sprintId,
        List<UUID> pbis,
        Instant addedAt) {
}
