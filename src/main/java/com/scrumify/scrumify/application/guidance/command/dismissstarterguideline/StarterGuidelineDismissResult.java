package com.scrumify.scrumify.application.guidance.command.dismissstarterguideline;

import java.time.Instant;
import java.util.UUID;

public record StarterGuidelineDismissResult(
        UUID projectId,
        UUID userId,
        boolean dismissed,
        Instant dismissedAt) {
}
