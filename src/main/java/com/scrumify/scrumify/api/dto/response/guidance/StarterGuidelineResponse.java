package com.scrumify.scrumify.api.dto.response.guidance;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StarterGuidelineResponse(
        UUID projectId,
        boolean dismissed,
        Instant dismissedAt,
        boolean completed,
        boolean visible,
        int completedStepsCount,
        int totalStepsCount,
        List<StarterStepResponse> steps) {
}
