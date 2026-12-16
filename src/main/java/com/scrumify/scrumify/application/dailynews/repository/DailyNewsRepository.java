package com.scrumify.scrumify.application.dailynews.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;

public interface DailyNewsRepository {
    DailyNewsResult.OverviewResult loadOverview(UUID userId);

    List<DailyNewsResult.ContinueWorkingTaskResult> findTopContinueWorkingTasks(UUID userId, int limit);

    List<DailyNewsResult.RecentProjectResult> findTopRecentProjects(UUID userId, int limit);

    Instant upsertProjectVisit(UUID userId, UUID projectId, Instant visitedAt);
}
