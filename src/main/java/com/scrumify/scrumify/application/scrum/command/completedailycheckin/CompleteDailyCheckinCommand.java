package com.scrumify.scrumify.application.scrum.command.completedailycheckin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailycheckin.NoWorklogReason;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public record CompleteDailyCheckinCommand(
        List<TaskUpdateItem> taskUpdates,
        NoWorklogReason noWorklogReason,
        String customReason) {

    public record TaskUpdateItem(
            UUID taskId,
            TaskStatus status,
            BigDecimal timeHours,
            LocalDate logDate,
            String description) {
    }
}
