package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.response.dailynews.DailyNewsResponse;
import com.scrumify.scrumify.api.dto.response.dailynews.ProjectVisitResponse;
import com.scrumify.scrumify.application.dailynews.command.recordprojectvisit.RecordProjectVisitCommand;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.application.dailynews.model.ProjectVisitResult;

public final class DailyNewsMapper {
    private DailyNewsMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static RecordProjectVisitCommand toVisitCommand(UUID projectId) {
        return new RecordProjectVisitCommand(projectId);
    }

    public static DailyNewsResponse toDailyNewsResponse(DailyNewsResult result) {
        var overview = new DailyNewsResponse.Overview(
                result.overview().unfinishedAssignedTasksCount(),
                result.overview().inProgressTasksCount(),
                result.overview().doneTasksCount(),
                result.overview().totalAssignedTasksCount(),
                result.overview().activeProjectsCount());

        var tasks = result.continueWorkingTasks().stream()
                .map(t -> new DailyNewsResponse.TaskItem(
                        t.id(),
                        t.code(),
                        t.title(),
                        t.status(),
                        t.priority(),
                        t.dueDate(),
                        t.pbiId(),
                        new DailyNewsResponse.ProjectSummary(
                                t.project().id(), t.project().name(), t.project().code()),
                        t.sprint() == null
                                ? null
                                : new DailyNewsResponse.SprintSummary(t.sprint().id(), t.sprint().name()),
                        t.updatedAt()))
                .toList();

        var projects = result.recentProjects().stream()
                .map(p -> new DailyNewsResponse.RecentProjectItem(
                        p.projectId(),
                        p.name(),
                        p.code(),
                        p.activeSprint() == null
                                ? null
                                : new DailyNewsResponse.ActiveSprintSummary(
                                        p.activeSprint().id(),
                                        p.activeSprint().name(),
                                        p.activeSprint().status()),
                        p.doneTasksCount(),
                        p.totalTasksCount(),
                        p.lastVisitedAt()))
                .toList();

        return new DailyNewsResponse(overview, tasks, projects);
    }

    public static ProjectVisitResponse toVisitResponse(ProjectVisitResult result) {
        return new ProjectVisitResponse(
                result.projectId(),
                result.userId(),
                result.lastVisitedAt());
    }
}
