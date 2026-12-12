package com.scrumify.scrumify.application.retrospective.command.completeretrospective;

import java.time.Instant;
import java.util.UUID;

public record RetrospectiveStatusResult(
        UUID id,
        String status,
        Instant completedAt) {
}
