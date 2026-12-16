package com.scrumify.scrumify.application.dailynews.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DailyNewsResult(
        OverviewResult overview,
        List<ContinueWorkingTaskResult> continueWorkingTasks,
        List<RecentProjectResult> recentProjects) {

    public record OverviewResult(
            int unfinishedAssignedTasksCount,
            int inProgressTasksCount,
            int doneTasksCount,
            int totalAssignedTasksCount,
            int activeProjectsCount) {
    }

    public record ContinueWorkingTaskResult(
            UUID id,
            String code,
            String title,
            String status,
            String priority,
            LocalDate dueDate,
            UUID pbiId,
            ProjectSummaryResult project,
            SprintSummaryResult sprint,
            Instant updatedAt) {
    }

    public record RecentProjectResult(
            UUID projectId,
            String name,
            String code,
            ActiveSprintSummaryResult activeSprint,
            int doneTasksCount,
            int totalTasksCount,
            Instant lastVisitedAt) {
    }

    public record ProjectSummaryResult(
            UUID id,
            String name,
            String code) {
    }

    public record SprintSummaryResult(
            UUID id,
            String name) {
    }

    public record ActiveSprintSummaryResult(
            UUID id,
            String name,
            String status) {
    }
}
