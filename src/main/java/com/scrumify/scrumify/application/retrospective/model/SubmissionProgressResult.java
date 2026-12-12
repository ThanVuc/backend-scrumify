package com.scrumify.scrumify.application.retrospective.model;

public record SubmissionProgressResult(
        int submittedCount,
        int totalMembersCount,
        boolean allSubmitted) {
}
