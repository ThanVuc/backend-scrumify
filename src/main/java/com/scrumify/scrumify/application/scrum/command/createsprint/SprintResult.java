package com.scrumify.scrumify.application.scrum.command.createsprint;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.sprint.Sprint;

public record SprintResult(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String goal,
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Instant completedAt,
        UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt) {

    public record UserSummaryResult(UUID id, String name) {
    }

    public static SprintResult from(Sprint sprint) {
        UserSummaryResult createdBySummary = sprint.getCreatedBy() == null
                ? null
                : new UserSummaryResult(sprint.getCreatedBy().getId(), sprint.getCreatedBy().getFullName());
        return new SprintResult(
                sprint.getId(),
                sprint.getProject().getId(),
                sprint.getCode(),
                sprint.getName(),
                sprint.getGoal(),
                sprint.getStatus().name(),
                sprint.getStartDate(),
                sprint.getEndDate(),
                sprint.getCompletedAt(),
                createdBySummary,
                sprint.getCreatedAt(),
                sprint.getUpdatedAt());
    }
}
