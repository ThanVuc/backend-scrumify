package com.scrumify.scrumify.infrastructure.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ActiveSprintProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ContinueWorkingTaskProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.ProjectTaskCountsProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.RecentProjectVisitProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyNewsRepository.TaskOverviewProjection;

class DailyNewsRepositoryImplTests {

    private JpaDailyNewsRepository jpaRepository;
    private DailyNewsRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaDailyNewsRepository.class);
        repository = new DailyNewsRepositoryImpl(jpaRepository);
    }

    @Test
    void loadOverviewAndContinueWorking_mapProjectionsCorrectly() {
        UUID userId = UUID.randomUUID();
        TaskOverviewProjection overviewProj = mock(TaskOverviewProjection.class);
        when(overviewProj.getUnfinishedCount()).thenReturn(7L);
        when(overviewProj.getInProgressCount()).thenReturn(2L);
        when(overviewProj.getDoneCount()).thenReturn(41L);
        when(overviewProj.getTotalCount()).thenReturn(48L);
        when(jpaRepository.findAssignedTaskCounts(userId)).thenReturn(overviewProj);
        when(jpaRepository.countActiveProjectsForUser(userId)).thenReturn(3L);

        DailyNewsResult.OverviewResult overview = repository.loadOverview(userId);
        assertThat(overview).isEqualTo(new DailyNewsResult.OverviewResult(7, 2, 41, 48, 3));

        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        ContinueWorkingTaskProjection taskProj = mock(ContinueWorkingTaskProjection.class);
        when(taskProj.getId()).thenReturn(taskId);
        when(taskProj.getCode()).thenReturn("SCRUM-10");
        when(taskProj.getTitle()).thenReturn("Implement API");
        when(taskProj.getStatus()).thenReturn(TaskStatus.INPROGRESS);
        when(taskProj.getPriority()).thenReturn(TaskPriority.HIGH);
        when(taskProj.getPbiId()).thenReturn(UUID.randomUUID());
        when(taskProj.getProjectId()).thenReturn(projectId);
        when(taskProj.getProjectName()).thenReturn("Scrumify");
        when(taskProj.getProjectCode()).thenReturn("SCRUM");
        when(taskProj.getSprintId()).thenReturn(null);
        when(taskProj.getUpdatedAt()).thenReturn(Instant.parse("2026-12-16T01:00:00Z"));
        when(jpaRepository.findContinueWorkingTasks(userId, PageRequest.of(0, 5)))
                .thenReturn(List.of(taskProj));

        var tasks = repository.findTopContinueWorkingTasks(userId, 5);
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).sprint()).isNull();
        assertThat(tasks.get(0).project().code()).isEqualTo("SCRUM");
    }

    @Test
    void findTopRecentProjects_batchesSprintAndCountsAndSkipsWhenEmpty() {
        UUID userId = UUID.randomUUID();
        when(jpaRepository.findRecentProjectVisits(userId, PageRequest.of(0, 5))).thenReturn(List.of());

        assertThat(repository.findTopRecentProjects(userId, 5)).isEmpty();
        verify(jpaRepository, never()).findActiveSprintsByProjectIdIn(any());
        verify(jpaRepository, never()).findProjectTaskCountsByProjectIdIn(any());

        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        Instant visitedAt = Instant.parse("2026-12-16T02:00:00Z");

        RecentProjectVisitProjection visit = mock(RecentProjectVisitProjection.class);
        when(visit.getProjectId()).thenReturn(projectId);
        when(visit.getName()).thenReturn("Scrumify");
        when(visit.getCode()).thenReturn("SCRUM");
        when(visit.getLastVisitedAt()).thenReturn(visitedAt);
        when(jpaRepository.findRecentProjectVisits(userId, PageRequest.of(0, 5))).thenReturn(List.of(visit));

        ActiveSprintProjection sprint = mock(ActiveSprintProjection.class);
        when(sprint.getProjectId()).thenReturn(projectId);
        when(sprint.getSprintId()).thenReturn(sprintId);
        when(sprint.getSprintName()).thenReturn("Sprint 4");
        when(sprint.getSprintStatus()).thenReturn(SprintStatus.ACTIVE);
        when(jpaRepository.findActiveSprintsByProjectIdIn(List.of(projectId))).thenReturn(List.of(sprint));

        ProjectTaskCountsProjection counts = mock(ProjectTaskCountsProjection.class);
        when(counts.getProjectId()).thenReturn(projectId);
        when(counts.getDoneCount()).thenReturn(18L);
        when(counts.getTotalCount()).thenReturn(20L);
        when(jpaRepository.findProjectTaskCountsByProjectIdIn(List.of(projectId))).thenReturn(List.of(counts));

        var recent = repository.findTopRecentProjects(userId, 5);
        assertThat(recent).hasSize(1);
        assertThat(recent.get(0).activeSprint().status()).isEqualTo("ACTIVE");
        assertThat(recent.get(0).doneTasksCount()).isEqualTo(18);
        assertThat(recent.get(0).totalTasksCount()).isEqualTo(20);

        repository.upsertProjectVisit(userId, projectId, visitedAt);
        verify(jpaRepository).upsertVisit(any(), eq(userId), eq(projectId), eq(visitedAt));
    }
}
