package com.scrumify.scrumify.application.scrum.query.detailpbi;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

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
        String workType,
        LocalDate startDate,
        LocalDate dueDate,
        String priority,
        BigDecimal estimatedTimeHour,
        BigDecimal loggedHours,
        PbiResult.UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public static TaskItemResult from(Task task) {
        return from(task, BigDecimal.ZERO);
    }

    public static TaskItemResult from(Task task, BigDecimal loggedHours) {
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
        String workType = task.getWorkType() == null
                ? TaskWorkType.DEVELOPMENT.name()
                : task.getWorkType().name();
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
                workType,
                task.getStartDate(),
                task.getDueDate(),
                task.getPriority().name(),
                task.getEstimatedTimeHour(),
                loggedHours == null ? BigDecimal.ZERO : loggedHours,
                createdBy,
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getArchivedAt());
    }
}
