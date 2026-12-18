package com.scrumify.scrumify.api.dto.response.statistic;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public record ActiveSprintStatisticResponse(
        boolean hasActiveSprint,
        SprintStatisticHeader sprint,
        ActiveSprintKpis kpis,
        List<BurndownPoint> burndown,
        PbiProgressSummary pbiProgress,
        TaskStatusDistribution taskStatusDistribution,
        List<WorkTypeHoursItem> estimatedVsActualByWorkType,
        DailyLoggedHoursSummary dailyLoggedHours) {

    public record SprintStatisticHeader(
            UUID id,
            String code,
            String name,
            LocalDate startDate,
            LocalDate endDate,
            int currentDay,
            int totalDays) {
    }

    public record ActiveSprintKpis(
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

    public record PbiProgressSummary(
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

    public record WorkTypeHoursItem(
            TaskWorkType workType,
            BigDecimal estimatedHours,
            BigDecimal actualHours) {
    }

    public record DailyLoggedHoursSummary(
            BigDecimal averageHoursPerDay,
            List<DailyLoggedHoursItem> days) {
    }

    public record DailyLoggedHoursItem(
            int dayNumber,
            LocalDate date,
            BigDecimal loggedHours) {
    }
}
