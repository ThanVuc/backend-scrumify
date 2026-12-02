package com.scrumify.scrumify.application.scrum.query.detailpbi;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.domain.entity.task.Task;

public record TaskItemResult(
        UUID id,
        String code,
        UUID pbiId,
        String pbiTitle,
        String pbiCode,
        UUID assigneeId,
        String assigneeName,
        PbiResult.SprintSummaryResult sprint,
        String title,
        String description,
        String status,
        boolean isDebt,
        LocalDate startDate,
        LocalDate dueDate,
        String priority,
        BigDecimal estimatedTimeHour,
        PbiResult.UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public static TaskItemResult from(Task task) {
        var pbi = task.getPbi();
        var sprint = pbi.getSprint() == null
                ? null
                : new PbiResult.SprintSummaryResult(
                        pbi.getSprint().getId(),
                        pbi.getSprint().getName(),
                        pbi.getSprint().getStatus().name());
        var createdBy = task.getCreatedBy() == null
                ? null
                : new PbiResult.UserSummaryResult(
                        task.getCreatedBy().getId(),
                        task.getCreatedBy().getFullName());
        return new TaskItemResult(
                task.getId(),
                task.getCode(),
                pbi.getId(),
                pbi.getTitle(),
                pbi.getCode(),
                task.getAssignee() == null ? null : task.getAssignee().getId(),
                task.getAssignee() == null ? null : task.getAssignee().getFullName(),
                sprint,
                task.getTitle(),
                task.getDescription(),
                task.getStatus().name(),
                task.isDebt(),
                task.getStartDate(),
                task.getDueDate(),
                task.getPriority().name(),
                task.getEstimatedTimeHour(),
                createdBy,
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getArchivedAt());
    }
}
