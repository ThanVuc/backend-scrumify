package com.scrumify.scrumify.application.guidance.model;

import java.util.List;
import java.util.UUID;

public record DetectGuidanceEvaluation(
        UUID projectId,
        boolean healthy,
        int activeWarningsCount,
        List<EvaluatedRecommendation> items) {
}
