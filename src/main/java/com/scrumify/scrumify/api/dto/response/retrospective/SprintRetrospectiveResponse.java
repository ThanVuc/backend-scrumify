package com.scrumify.scrumify.api.dto.response.retrospective;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SprintRetrospectiveResponse(
        UUID id,
        UUID projectId,
        UUID sprintId,
        String sprintName,
        String status,
        SubmissionProgressResponse submissionProgress,
        boolean hasCurrentUserSubmitted,
        List<RetrospectiveItemResponse> wentWellItems,
        List<RetrospectiveImprovementResponse> needsImprovementItems,
        PreviousRetroSummaryResponse previousRetro,
        Instant completedAt) {
}
