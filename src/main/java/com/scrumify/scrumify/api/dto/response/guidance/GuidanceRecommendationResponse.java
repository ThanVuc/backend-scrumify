package com.scrumify.scrumify.api.dto.response.guidance;

import java.util.UUID;

public record GuidanceRecommendationResponse(
        String ruleCode,
        String severity,
        String targetType,
        UUID targetId,
        String targetCode,
        String targetTitle,
        String title) {
}
