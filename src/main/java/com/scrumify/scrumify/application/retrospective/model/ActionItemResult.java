package com.scrumify.scrumify.application.retrospective.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;

public record ActionItemResult(
        UUID id,
        String title,
        String description,
        UserSummaryResult assignee,
        LocalDate dueDate,
        String status,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt) {

    public static ActionItemResult from(RetrospectiveActionItem item) {
        return new ActionItemResult(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                new UserSummaryResult(item.getAssignee().getId(), item.getAssignee().getFullName()),
                item.getDueDate(),
                item.getStatus().name(),
                item.getCompletedAt(),
                item.getCreatedAt(),
                item.getUpdatedAt());
    }
}
