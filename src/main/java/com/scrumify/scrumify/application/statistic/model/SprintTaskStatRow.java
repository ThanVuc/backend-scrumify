package com.scrumify.scrumify.application.statistic.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public record SprintTaskStatRow(
        UUID id,
        TaskStatus status,
        TaskWorkType workType,
        BigDecimal estimatedTimeHour) {
}
