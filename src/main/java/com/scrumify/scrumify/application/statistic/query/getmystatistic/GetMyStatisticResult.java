package com.scrumify.scrumify.application.statistic.query.getmystatistic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.statistic.model.StatisticRange;

public record GetMyStatisticResult(
        StatisticRange range,
        int sprintsCount,
        Kpis kpis,
        List<AccuracyTrendPoint> accuracyTrend,
        EstimationBreakdown estimationBreakdown,
        List<PersonalSprintHours> estimatedVsActualBySprint,
        CompletionSummary completionSummary) {

    public record Kpis(
            int completedTasksCount,
            BigDecimal totalLoggedHours,
            BigDecimal estimateAccuracyPercentage,
            BigDecimal estimationBiasHours) {
    }

    public record AccuracyTrendPoint(
            UUID sprintId,
            String sprintName,
            BigDecimal accuracyPercentage,
            BigDecimal biasHours) {
    }

    public record EstimationBreakdown(
            int evaluatedTasksCount,
            int accurateCount,
            BigDecimal accuratePercentage,
            int underestimatedCount,
            BigDecimal underestimatedPercentage,
            int overestimatedCount,
            BigDecimal overestimatedPercentage) {
    }

    public record PersonalSprintHours(
            UUID sprintId,
            String sprintName,
            BigDecimal estimatedHours,
            BigDecimal actualHours) {
    }

    public record CompletionSummary(
            BigDecimal averageHoursPerTask,
            int finishedWithinSprintCount,
            int totalCompletedTasksCount,
            BigDecimal finishedWithinSprintPercentage,
            String mostAccurateSprintName,
            BigDecimal mostAccurateSprintPercentage) {
    }
}
