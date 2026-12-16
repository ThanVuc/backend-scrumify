package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.dailynews.command.recordprojectvisit.RecordProjectVisitCommandHandler;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.application.dailynews.model.ProjectVisitResult;
import com.scrumify.scrumify.application.dailynews.query.getdailynews.GetDailyNewsQueryHandler;
import com.scrumify.scrumify.domain.exception.DailyNewsForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class DailyNewsControllerTests {

    private GetDailyNewsQueryHandler getDailyNewsQueryHandler;
    private RecordProjectVisitCommandHandler recordProjectVisitCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getDailyNewsQueryHandler = mock(GetDailyNewsQueryHandler.class);
        recordProjectVisitCommandHandler = mock(RecordProjectVisitCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new DailyNewsController(
                        getDailyNewsQueryHandler,
                        recordProjectVisitCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void getDailyNews_andRecordVisit_returnExpectedResponsesAndErrors() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-16T02:05:00Z");

        when(getDailyNewsQueryHandler.handle()).thenReturn(new DailyNewsResult(
                new DailyNewsResult.OverviewResult(7, 2, 41, 48, 3),
                List.of(new DailyNewsResult.ContinueWorkingTaskResult(
                        taskId, "TASK-024", "Implement OAuth", "INPROGRESS", "HIGH",
                        LocalDate.of(2026, 12, 16), UUID.randomUUID(),
                        new DailyNewsResult.ProjectSummaryResult(projectId, "Scrumify Core", "SCRUM"),
                        new DailyNewsResult.SprintSummaryResult(UUID.randomUUID(), "Sprint 4"),
                        now)),
                List.of(new DailyNewsResult.RecentProjectResult(
                        projectId, "Scrumify Core", "SCRUM",
                        new DailyNewsResult.ActiveSprintSummaryResult(UUID.randomUUID(), "Sprint 4", "ACTIVE"),
                        18, 20, now))));

        mockMvc.perform(get("/api/v1/daily-news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overview.unfinishedAssignedTasksCount").value(7))
                .andExpect(jsonPath("$.overview.activeProjectsCount").value(3))
                .andExpect(jsonPath("$.continueWorkingTasks[0].code").value("TASK-024"))
                .andExpect(jsonPath("$.recentProjects[0].doneTasksCount").value(18));

        when(recordProjectVisitCommandHandler.handle(any()))
                .thenReturn(new ProjectVisitResult(projectId, userId, now));
        mockMvc.perform(post("/api/v1/projects/{projectId}/visit", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()));

        mockMvc.perform(post("/api/v1/projects/{projectId}/visit", "invalid-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        doThrow(new DailyNewsForbiddenException()).when(recordProjectVisitCommandHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/visit", projectId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("daily_news.project.forbidden"));

        doThrow(new ProjectNotFoundException()).when(recordProjectVisitCommandHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/visit", projectId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("core.project.not_found"));
    }
}
