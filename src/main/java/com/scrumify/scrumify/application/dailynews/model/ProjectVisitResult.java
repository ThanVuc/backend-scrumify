package com.scrumify.scrumify.application.dailynews.model;

import java.time.Instant;
import java.util.UUID;

public record ProjectVisitResult(
        UUID projectId,
        UUID userId,
        Instant lastVisitedAt) {
}
