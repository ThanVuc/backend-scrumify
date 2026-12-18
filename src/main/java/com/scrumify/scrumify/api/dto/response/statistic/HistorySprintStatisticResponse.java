package com.scrumify.scrumify.api.dto.response.statistic;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record HistorySprintStatisticResponse(
        HistoricalVelocitySummary velocity,
        List<CompletedSprintOption> completedSprints,
        SelectedHistorySprintDetail selectedSprint) {

    public record HistoricalVelocitySummary(
            BigDecimal averageVelocitySp,
            List<VelocitySprintPoint> sprints) {
    }

    public record VelocitySprintPoint(
            UUID sprintId,
            String name,
            LocalDate startDate,
            LocalDate endDate,
            int committedSp,
            int deliveredSp) {
    }

    public record CompletedSprintOption(
            UUID id,
            String code,
            String name,
            LocalDate startDate,
            LocalDate endDate,
            Instant completedAt) {
    }

    public record SelectedHistorySprintDetail(
            UUID sprintId,
            String name,
            LocalDate startDate,
            LocalDate endDate,
            int committedSp,
            int deliveredSp,
            BigDecimal deliveryRatePercentage,
            int committedPbisCount,
            int completedPbisCount,
            BigDecimal pbiCompletionPercentage,
            int totalTasksCount,
            int completedTasksCount,
            BigDecimal taskCompletionPercentage,
            BigDecimal estimatedHours,
            BigDecimal loggedHours) {
    }
}
