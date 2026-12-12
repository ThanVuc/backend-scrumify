package com.scrumify.scrumify.api.dto.response.retrospective;

import java.time.Instant;
import java.util.UUID;

public record SubmitReflectionResponse(
        UUID retrospectiveId,
        String status,
        SubmissionProgressResponse submissionProgress,
        Instant submittedAt) {
}
