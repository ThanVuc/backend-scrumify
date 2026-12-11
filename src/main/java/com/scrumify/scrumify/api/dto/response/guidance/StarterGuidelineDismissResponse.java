package com.scrumify.scrumify.api.dto.response.guidance;

import java.time.Instant;
import java.util.UUID;

public record StarterGuidelineDismissResponse(
        UUID projectId,
        UUID userId,
        boolean dismissed,
        Instant dismissedAt) {
}
