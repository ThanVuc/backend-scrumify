package com.scrumify.scrumify.application.statistic.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CompletedSprintSummaryRow(
        UUID id,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Instant completedAt) {
}
