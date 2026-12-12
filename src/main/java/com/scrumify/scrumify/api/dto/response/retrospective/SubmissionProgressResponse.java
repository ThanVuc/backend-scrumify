package com.scrumify.scrumify.api.dto.response.retrospective;

public record SubmissionProgressResponse(
        int submittedCount,
        int totalMembersCount,
        boolean allSubmitted) {
}
