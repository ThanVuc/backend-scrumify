package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.statistic.model.StatisticRange;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.StatisticForbiddenException;

class StatisticControllerTests {

    private MockMvc mockMvc;
    private GetActiveSprintStatisticQueryHandler activeHandler;
    private GetHistorySprintStatisticQueryHandler historyHandler;
    private GetMyStatisticQueryHandler myHandler;

    @BeforeEach
    void setUp() {
        activeHandler = mock(GetActiveSprintStatisticQueryHandler.class);
        historyHandler = mock(GetHistorySprintStatisticQueryHandler.class);
        myHandler = mock(GetMyStatisticQueryHandler.class);
        var controller = new StatisticController(activeHandler, historyHandler, myHandler);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getActiveSprintStatistic_returnsOkAndHandlesErrors() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(activeHandler.handle(any())).thenReturn(new GetActiveSprintStatisticResult(
                true,
                new GetActiveSprintStatisticResult.SprintHeader(
                        UUID.randomUUID(), "SPR-1", "Sprint 1",
                        LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 24), 3, 15),
                new GetActiveSprintStatisticResult.Kpis(
                        20, 10, new BigDecimal("50.0"),
                        4, 2, new BigDecimal("50.0"),
                        new BigDecimal("12.00"), new BigDecimal("16.00")),
                List.of(),
                new GetActiveSprintStatisticResult.PbiProgress(1, 1, 2, new BigDecimal("50.0")),
                new GetActiveSprintStatisticResult.TaskStatusDistribution(4, 1, 1, 0, 2),
                List.of(),
                new GetActiveSprintStatisticResult.DailyLoggedHours(new BigDecimal("4.0"), List.of())));

        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/sprint", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActiveSprint").value(true))
                .andExpect(jsonPath("$.sprint.code").value("SPR-1"))
                .andExpect(jsonPath("$.kpis.totalStoryPoints").value(20));

        mockMvc.perform(get("/api/v1/projects/not-a-uuid/statistics/sprint"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        when(activeHandler.handle(any())).thenThrow(new StatisticForbiddenException());
        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/sprint", projectId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("statistic.access.forbidden"));
    }

    @Test
    void getHistorySprintStatistic_returnsOkAndHandles404() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(historyHandler.handle(any())).thenReturn(new GetHistorySprintStatisticResult(
                new GetHistorySprintStatisticResult.VelocitySummary(new BigDecimal("20.0"), List.of()),
                List.of(),
                null));

        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/history", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.velocity.averageVelocitySp").value(20.0));

        when(historyHandler.handle(any())).thenThrow(new ProjectNotFoundException());
        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/history", projectId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("core.project.not_found"));
    }

    @Test
    void getMyStatistic_returnsOkAndRejectsInvalidRange() throws Exception {
        UUID projectId = UUID.randomUUID();
        when(myHandler.handle(any())).thenReturn(new GetMyStatisticResult(
                StatisticRange.LAST_3,
                3,
                new GetMyStatisticResult.Kpis(5, new BigDecimal("15.00"), new BigDecimal("80.0"), new BigDecimal("0.2")),
                List.of(),
                new GetMyStatisticResult.EstimationBreakdown(
                        5, 4, new BigDecimal("80.0"),
                        1, new BigDecimal("20.0"),
                        0, new BigDecimal("0.0")),
                List.of(),
                new GetMyStatisticResult.CompletionSummary(
                        new BigDecimal("3.0"), 5, 5, new BigDecimal("100.0"),
                        "Sprint 3", new BigDecimal("100.0"))));

        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/me", projectId)
                        .param("range", "LAST_3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.range").value("LAST_3"))
                .andExpect(jsonPath("$.sprintsCount").value(3))
                .andExpect(jsonPath("$.kpis.estimateAccuracyPercentage").value(80.0));

        mockMvc.perform(get("/api/v1/projects/{projectId}/statistics/me", projectId)
                        .param("range", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
