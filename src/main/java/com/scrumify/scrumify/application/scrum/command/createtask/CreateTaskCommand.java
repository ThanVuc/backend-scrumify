package com.scrumify.scrumify.application.scrum.command.createtask;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskPriority;

public record CreateTaskCommand(
        UUID projectId,
        String title,
        String description,
        UUID pbiId,
        Boolean isDebt,
        UUID assigneeId,
        LocalDate startDate,
        LocalDate dueDate,
        TaskPriority priority,
        BigDecimal estimatedTimeHour) {
}
