package com.scrumify.scrumify.api.dto.response.retrospective;

import java.util.List;
import java.util.UUID;

public record RetrospectiveImprovementResponse(
        UUID id,
        String content,
        List<ActionItemResponse> actionItems) {
}
