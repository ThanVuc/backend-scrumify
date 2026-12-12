package com.scrumify.scrumify.application.retrospective.query.getretrospective;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.retrospective.model.PreviousRetroSummaryResult;
import com.scrumify.scrumify.application.retrospective.model.RetrospectiveImprovementResult;
import com.scrumify.scrumify.application.retrospective.model.RetrospectiveItemResult;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;

public record SprintRetrospectiveResult(
        UUID id,
        UUID projectId,
        UUID sprintId,
        String sprintName,
        String status,
        SubmissionProgressResult submissionProgress,
        boolean hasCurrentUserSubmitted,
        List<RetrospectiveItemResult> wentWellItems,
        List<RetrospectiveImprovementResult> needsImprovementItems,
        PreviousRetroSummaryResult previousRetro,
        Instant completedAt) {
}
