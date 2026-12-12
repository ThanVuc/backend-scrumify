package com.scrumify.scrumify.api.dto.response.retrospective;

import java.time.Instant;
import java.util.UUID;

public record RetrospectiveStatusResponse(
        UUID id,
        String status,
        Instant completedAt) {
}
