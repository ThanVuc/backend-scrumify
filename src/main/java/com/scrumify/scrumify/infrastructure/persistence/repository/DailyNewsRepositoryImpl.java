package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.ActiveSprintSummaryResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.ContinueWorkingTaskResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.OverviewResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.ProjectSummaryResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.RecentProjectResult;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult.SprintSummaryResult;
import com.scrumify.scrumify.application.dailynews.repository.DailyNewsRepository;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ActiveSprintProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ContinueWorkingTaskProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ProjectTaskCountsProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.RecentProjectVisitProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.TaskOverviewProjection;

@Repository
public class DailyNewsRepositoryImpl implements DailyNewsRepository {
    private final JpaDailyNewsRepository jpaRepository;

    public DailyNewsRepositoryImpl(JpaDailyNewsRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public OverviewResult loadOverview(UUID userId) {
        TaskOverviewProjection taskCounts = jpaRepository.findAssignedTaskCounts(userId);
        int unfinished = taskCounts == null ? 0 : (int) taskCounts.getUnfinishedCount();
        int inProgress = taskCounts == null ? 0 : (int) taskCounts.getInProgressCount();
        int done = taskCounts == null ? 0 : (int) taskCounts.getDoneCount();
        int total = taskCounts == null ? 0 : (int) taskCounts.getTotalCount();
        int activeProjects = (int) jpaRepository.countActiveProjectsForUser(userId);
        return new OverviewResult(unfinished, inProgress, done, total, activeProjects);
    }

    @Override
    public List<ContinueWorkingTaskResult> findTopContinueWorkingTasks(UUID userId, int limit) {
        return jpaRepository.findContinueWorkingTasks(userId, PageRequest.of(0, limit)).stream()
                .map(DailyNewsRepositoryImpl::toTaskResult)
                .toList();
    }

    @Override
    public List<RecentProjectResult> findTopRecentProjects(UUID userId, int limit) {
        List<RecentProjectVisitProjection> visits = jpaRepository
                .findRecentProjectVisits(userId, PageRequest.of(0, limit));
        if (visits.isEmpty()) {
            return List.of();
        }

        List<UUID> projectIds = visits.stream()
                .map(RecentProjectVisitProjection::getProjectId)
                .toList();

        Map<UUID, ActiveSprintSummaryResult> activeSprintsByProjectId = jpaRepository
                .findActiveSprintsByProjectIdIn(projectIds).stream()
                .collect(Collectors.toMap(
                        ActiveSprintProjection::getProjectId,
                        s -> new ActiveSprintSummaryResult(
                                s.getSprintId(), s.getSprintName(), s.getSprintStatus().name()),
                        (first, second) -> first));

        Map<UUID, ProjectTaskCountsProjection> taskCountsByProjectId = jpaRepository
                .findProjectTaskCountsByProjectIdIn(projectIds).stream()
                .collect(Collectors.toMap(
                        ProjectTaskCountsProjection::getProjectId,
                        c -> c));

        return visits.stream()
                .map(v -> {
                    ProjectTaskCountsProjection counts = taskCountsByProjectId.get(v.getProjectId());
                    int done = counts == null ? 0 : (int) counts.getDoneCount();
                    int total = counts == null ? 0 : (int) counts.getTotalCount();
                    return new RecentProjectResult(
                            v.getProjectId(),
                            v.getName(),
                            v.getCode(),
                            activeSprintsByProjectId.get(v.getProjectId()),
                            done,
                            total,
                            v.getLastVisitedAt());
                })
                .toList();
    }

    @Override
    public Instant upsertProjectVisit(UUID userId, UUID projectId, Instant visitedAt) {
        UUID id = UuidCreator.getTimeOrderedEpoch(visitedAt);
        jpaRepository.upsertVisit(id, userId, projectId, visitedAt);
        return visitedAt;
    }

    private static ContinueWorkingTaskResult toTaskResult(ContinueWorkingTaskProjection t) {
        SprintSummaryResult sprint = t.getSprintId() == null
                ? null
                : new SprintSummaryResult(t.getSprintId(), t.getSprintName());
        return new ContinueWorkingTaskResult(
                t.getId(),
                t.getCode(),
                t.getTitle(),
                t.getStatus().name(),
                t.getPriority().name(),
                t.getDueDate(),
                t.getPbiId(),
                new ProjectSummaryResult(t.getProjectId(), t.getProjectName(), t.getProjectCode()),
                sprint,
                t.getUpdatedAt());
    }
}
