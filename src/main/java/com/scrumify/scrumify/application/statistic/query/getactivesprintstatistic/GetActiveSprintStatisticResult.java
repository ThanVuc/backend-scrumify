package com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public record GetActiveSprintStatisticResult(
        boolean hasActiveSprint,
        SprintHeader sprint,
        Kpis kpis,
        List<BurndownPoint> burndown,
        PbiProgress pbiProgress,
        TaskStatusDistribution taskStatusDistribution,
        List<WorkTypeHours> estimatedVsActualByWorkType,
        DailyLoggedHours dailyLoggedHours) {

    public record SprintHeader(
            UUID id,
            String code,
            String name,
            LocalDate startDate,
            LocalDate endDate,
            int currentDay,
            int totalDays) {
    }

    public record Kpis(
            int totalStoryPoints,
            int completedStoryPoints,
            BigDecimal completedStoryPointsPercentage,
            int totalTasksCount,
            int completedTasksCount,
            BigDecimal completedTasksPercentage,
            BigDecimal totalLoggedHours,
            BigDecimal totalEstimatedHours) {
    }

    public record BurndownPoint(
            int dayNumber,
            LocalDate date,
            BigDecimal idealRemainingSp,
            BigDecimal actualRemainingSp) {
    }

    public record PbiProgress(
            int completedCount,
            int remainingCount,
            int totalCount,
            BigDecimal completionPercentage) {
    }

    public record TaskStatusDistribution(
            int totalTasksCount,
            int todoCount,
            int inProgressCount,
            int inReviewCount,
            int doneCount) {
    }

    public record WorkTypeHours(
            TaskWorkType workType,
            BigDecimal estimatedHours,
            BigDecimal actualHours) {
    }

    public record DailyLoggedHours(
            BigDecimal averageHoursPerDay,
            List<DailyLoggedHoursPoint> days) {
    }

    public record DailyLoggedHoursPoint(
            int dayNumber,
            LocalDate date,
            BigDecimal loggedHours) {
    }
}
