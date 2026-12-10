package com.scrumify.scrumify.application.scrum.command.updatetask;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public record UpdateTaskCommand(
        UUID projectId,
        UUID taskId,
        boolean titlePresent,
        String title,
        boolean descriptionPresent,
        String description,
        boolean statusPresent,
        TaskStatus status,
        boolean pbiIdPresent,
        UUID pbiId,
        boolean isDebtPresent,
        Boolean isDebt,
        boolean workTypePresent,
        TaskWorkType workType,
        boolean assigneeIdPresent,
        UUID assigneeId,
        boolean startDatePresent,
        LocalDate startDate,
        boolean dueDatePresent,
        LocalDate dueDate,
        boolean priorityPresent,
        TaskPriority priority,
        boolean estimatedTimeHourPresent,
        BigDecimal estimatedTimeHour,
        boolean moveBelowTaskIdPresent,
        UUID moveBelowTaskId,
        Boolean archived) {
}
