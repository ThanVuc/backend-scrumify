package com.scrumify.scrumify.api.dto.response.retrospective;

import java.util.List;
import java.util.UUID;

public record PreviousRetroSummaryResponse(
        UUID sprintId,
        String sprintName,
        List<RetrospectiveImprovementResponse> needsImprovementItems) {
}
