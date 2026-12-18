package com.scrumify.scrumify.application.statistic.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PersonalTaskStatRow(
        UUID taskId,
        UUID sprintId,
        String sprintName,
        LocalDate sprintEndDate,
        BigDecimal estimatedTimeHour,
        Instant completedAt,
        BigDecimal actualLoggedHours) {
}
