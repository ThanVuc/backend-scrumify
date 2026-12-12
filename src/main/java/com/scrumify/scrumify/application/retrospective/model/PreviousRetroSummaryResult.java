package com.scrumify.scrumify.application.retrospective.model;

import java.util.List;
import java.util.UUID;

public record PreviousRetroSummaryResult(
        UUID sprintId,
        String sprintName,
        List<RetrospectiveImprovementResult> needsImprovementItems) {
}
