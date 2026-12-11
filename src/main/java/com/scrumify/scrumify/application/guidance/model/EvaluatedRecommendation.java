package com.scrumify.scrumify.application.guidance.model;

import java.util.UUID;

public record EvaluatedRecommendation(
        RecommendationCode code,
        GuidanceSeverity severity,
        String targetType,
        UUID targetId,
        String targetCode,
        String targetTitle,
        String title) {

    public static EvaluatedRecommendation from(
            RecommendationCode code,
            UUID targetId,
            String targetCode,
            String targetTitle) {
        return new EvaluatedRecommendation(
                code,
                code.getDefaultSeverity(),
                code.getTargetType(),
                targetId,
                targetCode,
                targetTitle,
                code.getDefaultTitle());
    }
}
