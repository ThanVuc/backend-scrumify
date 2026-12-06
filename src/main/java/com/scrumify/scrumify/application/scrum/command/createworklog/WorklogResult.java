package com.scrumify.scrumify.application.scrum.command.createworklog;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.worklog.Worklog;

public record WorklogResult(
        UUID id,
        UUID taskId,
        UUID assigneeId,
        BigDecimal timeHours,
        LocalDate logDate,
        String description,
        Instant createdAt,
        Instant updatedAt) {

    public static WorklogResult from(Worklog worklog) {
        return new WorklogResult(
                worklog.getId(),
                worklog.getTask().getId(),
                worklog.getAssignee().getId(),
                worklog.getTimeHours(),
                worklog.getLogDate(),
                worklog.getDescription(),
                worklog.getCreatedAt(),
                worklog.getUpdatedAt());
    }
}
