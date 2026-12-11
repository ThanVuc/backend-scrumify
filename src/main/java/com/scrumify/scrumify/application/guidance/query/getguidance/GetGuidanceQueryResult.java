package com.scrumify.scrumify.application.guidance.query.getguidance;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GetGuidanceQueryResult(
        UUID projectId,
        StarterResult starter,
        DetectResult detect) {

    public record StarterResult(
            UUID projectId,
            boolean dismissed,
            Instant dismissedAt,
            boolean completed,
            boolean visible,
            int completedStepsCount,
            int totalStepsCount,
            List<StarterStepResult> steps) {
    }

    public record StarterStepResult(
            String key,
            String title,
            String description,
            boolean completed) {
    }

    public record DetectResult(
            UUID projectId,
            boolean healthy,
            int activeWarningsCount,
            List<RecommendationResult> items) {
    }

    public record RecommendationResult(
            String ruleCode,
            String severity,
            String targetType,
            UUID targetId,
            String targetCode,
            String targetTitle,
            String title) {
    }
}
