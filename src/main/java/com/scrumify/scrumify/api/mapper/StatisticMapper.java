package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.response.statistic.ActiveSprintStatisticResponse;
import com.scrumify.scrumify.api.dto.response.statistic.HistorySprintStatisticResponse;
import com.scrumify.scrumify.api.dto.response.statistic.MyStatisticResponse;
import com.scrumify.scrumify.application.statistic.model.StatisticRange;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult;

public final class StatisticMapper {
    private StatisticMapper() {
    }

    public static GetActiveSprintStatisticQuery toActiveSprintQuery(UUID projectId) {
        return new GetActiveSprintStatisticQuery(projectId);
    }

    public static GetHistorySprintStatisticQuery toHistoryQuery(UUID projectId, UUID sprintId) {
        return new GetHistorySprintStatisticQuery(projectId, sprintId);
    }

    public static GetMyStatisticQuery toMyStatisticQuery(UUID projectId, StatisticRange range) {
        return new GetMyStatisticQuery(projectId, range);
    }

    public static ActiveSprintStatisticResponse toActiveSprintResponse(GetActiveSprintStatisticResult r) {
        var sprint = r.sprint() == null ? null : new ActiveSprintStatisticResponse.SprintStatisticHeader(
                r.sprint().id(),
                r.sprint().code(),
                r.sprint().name(),
                r.sprint().startDate(),
                r.sprint().endDate(),
                r.sprint().currentDay(),
                r.sprint().totalDays());

        var kpis = r.kpis() == null ? null : new ActiveSprintStatisticResponse.ActiveSprintKpis(
                r.kpis().totalStoryPoints(),
                r.kpis().completedStoryPoints(),
                r.kpis().completedStoryPointsPercentage(),
                r.kpis().totalTasksCount(),
                r.kpis().completedTasksCount(),
                r.kpis().completedTasksPercentage(),
                r.kpis().totalLoggedHours(),
                r.kpis().totalEstimatedHours());

        var burndown = r.burndown().stream()
                .map(b -> new ActiveSprintStatisticResponse.BurndownPoint(
                        b.dayNumber(), b.date(), b.idealRemainingSp(), b.actualRemainingSp()))
                .toList();

        var pbiProgress = r.pbiProgress() == null ? null : new ActiveSprintStatisticResponse.PbiProgressSummary(
                r.pbiProgress().completedCount(),
                r.pbiProgress().remainingCount(),
                r.pbiProgress().totalCount(),
                r.pbiProgress().completionPercentage());

        var taskStatus = r.taskStatusDistribution() == null
                ? null
                : new ActiveSprintStatisticResponse.TaskStatusDistribution(
                        r.taskStatusDistribution().totalTasksCount(),
                        r.taskStatusDistribution().todoCount(),
                        r.taskStatusDistribution().inProgressCount(),
                        r.taskStatusDistribution().inReviewCount(),
                        r.taskStatusDistribution().doneCount());

        var workTypeHours = r.estimatedVsActualByWorkType().stream()
                .map(w -> new ActiveSprintStatisticResponse.WorkTypeHoursItem(
                        w.workType(), w.estimatedHours(), w.actualHours()))
                .toList();

        var dailyLogged = r.dailyLoggedHours() == null
                ? null
                : new ActiveSprintStatisticResponse.DailyLoggedHoursSummary(
                        r.dailyLoggedHours().averageHoursPerDay(),
                        r.dailyLoggedHours().days().stream()
                                .map(d -> new ActiveSprintStatisticResponse.DailyLoggedHoursItem(
                                        d.dayNumber(), d.date(), d.loggedHours()))
                                .toList());

        return new ActiveSprintStatisticResponse(
                r.hasActiveSprint(),
                sprint,
                kpis,
                burndown,
                pbiProgress,
                taskStatus,
                workTypeHours,
                dailyLogged);
    }

    public static HistorySprintStatisticResponse toHistoryResponse(GetHistorySprintStatisticResult r) {
        var velocity = new HistorySprintStatisticResponse.HistoricalVelocitySummary(
                r.velocity().averageVelocitySp(),
                r.velocity().sprints().stream()
                        .map(s -> new HistorySprintStatisticResponse.VelocitySprintPoint(
                                s.sprintId(), s.name(), s.startDate(), s.endDate(),
                                s.committedSp(), s.deliveredSp()))
                        .toList());

        var options = r.completedSprints().stream()
                .map(o -> new HistorySprintStatisticResponse.CompletedSprintOption(
                        o.id(), o.code(), o.name(), o.startDate(), o.endDate(), o.completedAt()))
                .toList();

        var selected = r.selectedSprint() == null
                ? null
                : new HistorySprintStatisticResponse.SelectedHistorySprintDetail(
                        r.selectedSprint().sprintId(),
                        r.selectedSprint().name(),
                        r.selectedSprint().startDate(),
                        r.selectedSprint().endDate(),
                        r.selectedSprint().committedSp(),
                        r.selectedSprint().deliveredSp(),
                        r.selectedSprint().deliveryRatePercentage(),
                        r.selectedSprint().committedPbisCount(),
                        r.selectedSprint().completedPbisCount(),
                        r.selectedSprint().pbiCompletionPercentage(),
                        r.selectedSprint().totalTasksCount(),
                        r.selectedSprint().completedTasksCount(),
                        r.selectedSprint().taskCompletionPercentage(),
                        r.selectedSprint().estimatedHours(),
                        r.selectedSprint().loggedHours());

        return new HistorySprintStatisticResponse(velocity, options, selected);
    }

    public static MyStatisticResponse toMyStatisticResponse(GetMyStatisticResult r) {
        var kpis = new MyStatisticResponse.MyStatisticKpis(
                r.kpis().completedTasksCount(),
                r.kpis().totalLoggedHours(),
                r.kpis().estimateAccuracyPercentage(),
                r.kpis().estimationBiasHours());

        var trend = r.accuracyTrend().stream()
                .map(t -> new MyStatisticResponse.AccuracyTrendPoint(
                        t.sprintId(), t.sprintName(), t.accuracyPercentage(), t.biasHours()))
                .toList();

        var breakdown = new MyStatisticResponse.EstimationBreakdown(
                r.estimationBreakdown().evaluatedTasksCount(),
                r.estimationBreakdown().accurateCount(),
                r.estimationBreakdown().accuratePercentage(),
                r.estimationBreakdown().underestimatedCount(),
                r.estimationBreakdown().underestimatedPercentage(),
                r.estimationBreakdown().overestimatedCount(),
                r.estimationBreakdown().overestimatedPercentage());

        var sprintHours = r.estimatedVsActualBySprint().stream()
                .map(h -> new MyStatisticResponse.PersonalSprintHoursItem(
                        h.sprintId(), h.sprintName(), h.estimatedHours(), h.actualHours()))
                .toList();

        var summary = new MyStatisticResponse.PersonalCompletionSummary(
                r.completionSummary().averageHoursPerTask(),
                r.completionSummary().finishedWithinSprintCount(),
                r.completionSummary().totalCompletedTasksCount(),
                r.completionSummary().finishedWithinSprintPercentage(),
                r.completionSummary().mostAccurateSprintName(),
                r.completionSummary().mostAccurateSprintPercentage());

        return new MyStatisticResponse(
                r.range(),
                r.sprintsCount(),
                kpis,
                trend,
                breakdown,
                sprintHours,
                summary);
    }
}
