package com.scrumify.scrumify.api.dto.response.guidance;

import java.util.List;
import java.util.UUID;

public record DetectGuidanceResponse(
        UUID projectId,
        boolean healthy,
        int activeWarningsCount,
        List<GuidanceRecommendationResponse> items) {
}
