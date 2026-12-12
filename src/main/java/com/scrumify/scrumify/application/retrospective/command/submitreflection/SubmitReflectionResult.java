package com.scrumify.scrumify.application.retrospective.command.submitreflection;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;

public record SubmitReflectionResult(
        UUID retrospectiveId,
        String status,
        SubmissionProgressResult submissionProgress,
        Instant submittedAt) {
}
