package com.scrumify.scrumify.api.dto.response.dailynews;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DailyNewsResponse(
        Overview overview,
        List<TaskItem> continueWorkingTasks,
        List<RecentProjectItem> recentProjects) {

    public record Overview(
            int unfinishedAssignedTasksCount,
            int inProgressTasksCount,
            int doneTasksCount,
            int totalAssignedTasksCount,
            int activeProjectsCount) {
    }

    public record TaskItem(
            UUID id,
            String code,
            String title,
            String status,
            String priority,
            LocalDate dueDate,
            UUID pbiId,
            ProjectSummary project,
            SprintSummary sprint,
            Instant updatedAt) {
    }

    public record RecentProjectItem(
            UUID projectId,
            String name,
            String code,
            ActiveSprintSummary activeSprint,
            int doneTasksCount,
            int totalTasksCount,
            Instant lastVisitedAt) {
    }

    public record ProjectSummary(
            UUID id,
            String name,
            String code) {
    }

    public record SprintSummary(
            UUID id,
            String name) {
    }

    public record ActiveSprintSummary(
            UUID id,
            String name,
            String status) {
    }
}
