package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin.CompleteDailyCheckinCommandHandler;
import com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin.DailyCheckinResult;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.DailyCheckinTodayResult;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.GetTodayDailyCheckinQueryHandler;
import com.scrumify.scrumify.domain.exception.DailyCheckinAlreadyCompletedException;
import com.scrumify.scrumify.domain.exception.DailyCheckinReasonRequiredException;
import com.scrumify.scrumify.domain.exception.DailyCheckinTaskForbiddenException;

class DailyCheckinControllerTests {

    private GetTodayDailyCheckinQueryHandler getTodayDailyCheckinQueryHandler;
    private CompleteDailyCheckinCommandHandler completeDailyCheckinCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getTodayDailyCheckinQueryHandler = mock(GetTodayDailyCheckinQueryHandler.class);
        completeDailyCheckinCommandHandler = mock(CompleteDailyCheckinCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new DailyCheckinController(
                        getTodayDailyCheckinQueryHandler,
                        completeDailyCheckinCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void getToday_returns200WithSummaryAndAssignedTasks() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        when(getTodayDailyCheckinQueryHandler.handle(any())).thenReturn(new DailyCheckinTodayResult(
                true,
                sprintId,
                LocalDate.of(2026, 12, 7),
                LocalDate.of(2026, 12, 6),
                "PARTIAL_WORKLOG",
                new DailyCheckinTodayResult.SummaryResult(2, 1, new BigDecimal("1.50")),
                List.of(new DailyCheckinTodayResult.TaskItemResult(
                        taskId, projectId, "SCR-125", "Build OAuth", "INPROGRESS", BigDecimal.ZERO, false)),
                null));

        mockMvc.perform(get("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today",
                        projectId, sprintId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.required").value(true))
                .andExpect(jsonPath("$.sprintId").value(sprintId.toString()))
                .andExpect(jsonPath("$.checkinDate").value("2026-12-07"))
                .andExpect(jsonPath("$.targetDate").value("2026-12-06"))
                .andExpect(jsonPath("$.scenario").value("PARTIAL_WORKLOG"))
                .andExpect(jsonPath("$.summary.assignedTasksCount").value(2))
                .andExpect(jsonPath("$.summary.loggedTasksCount").value(1))
                .andExpect(jsonPath("$.summary.totalLoggedHours").value(1.50))
                .andExpect(jsonPath("$.assignedTasks[0].id").value(taskId.toString()))
                .andExpect(jsonPath("$.assignedTasks[0].hasWorklog").value(false))
                .andExpect(jsonPath("$.checkin").doesNotExist());

        verify(getTodayDailyCheckinQueryHandler).handle(argThat(q ->
                q.projectId().equals(projectId) && q.sprintId().equals(sprintId)));
    }

    @Test
    void complete_handlesValidRequestsAndErrorStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-07T08:00:00Z");

        when(completeDailyCheckinCommandHandler.handle(any())).thenReturn(new DailyCheckinResult(
                id, userId, sprintId, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 6),
                "LOGGED", null, null, now, now, now));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "taskUpdates": [
                                    {
                                      "taskId": "%s",
                                      "status": "INPROGRESS",
                                      "timeHours": 1.5,
                                      "logDate": "2026-12-06",
                                      "description": "Worked on auth"
                                    }
                                  ]
                                }
                                """.formatted(taskId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.sprintId").value(sprintId.toString()))
                .andExpect(jsonPath("$.status").value("LOGGED"));

        verify(completeDailyCheckinCommandHandler).handle(argThat(cmd ->
                cmd.projectId().equals(projectId)
                        && cmd.sprintId().equals(sprintId)
                        && cmd.taskUpdates().size() == 1
                        && cmd.taskUpdates().get(0).taskId().equals(taskId)));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"taskUpdates":[{"taskId":"%s"}]}
                                """.formatted(taskId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"noWorklogReason":"OTHER","customReason":"  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        doThrow(new DailyCheckinTaskForbiddenException()).when(completeDailyCheckinCommandHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("daily_checkin.task.forbidden"));

        doThrow(new DailyCheckinAlreadyCompletedException()).when(completeDailyCheckinCommandHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("daily_checkin.checkin.already_completed"));

        doThrow(new DailyCheckinReasonRequiredException()).when(completeDailyCheckinCommandHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins/today/complete",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("daily_checkin.checkin.reason_required"));
    }
}
