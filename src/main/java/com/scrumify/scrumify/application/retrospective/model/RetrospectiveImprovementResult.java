package com.scrumify.scrumify.application.retrospective.model;

import java.util.List;
import java.util.UUID;

public record RetrospectiveImprovementResult(
        UUID id,
        String content,
        List<ActionItemResult> actionItems) {
}
