package com.scrumify.scrumify.api.dto.response.statistic;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.statistic.model.StatisticRange;

public record MyStatisticResponse(
        StatisticRange range,
        int sprintsCount,
        MyStatisticKpis kpis,
        List<AccuracyTrendPoint> accuracyTrend,
        EstimationBreakdown estimationBreakdown,
        List<PersonalSprintHoursItem> estimatedVsActualBySprint,
        PersonalCompletionSummary completionSummary) {

    public record MyStatisticKpis(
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

    public record PersonalSprintHoursItem(
            UUID sprintId,
            String sprintName,
            BigDecimal estimatedHours,
            BigDecimal actualHours) {
    }

    public record PersonalCompletionSummary(
            BigDecimal averageHoursPerTask,
            int finishedWithinSprintCount,
            int totalCompletedTasksCount,
            BigDecimal finishedWithinSprintPercentage,
            String mostAccurateSprintName,
            BigDecimal mostAccurateSprintPercentage) {
    }
}
