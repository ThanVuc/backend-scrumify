package com.scrumify.scrumify.api.dto.response.dailynews;

import java.time.Instant;
import java.util.UUID;

public record ProjectVisitResponse(
        UUID projectId,
        UUID userId,
        Instant lastVisitedAt) {
}
