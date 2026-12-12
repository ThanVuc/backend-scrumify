package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.CompleteRetrospectiveCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.RetrospectiveStatusResult;
import com.scrumify.scrumify.application.retrospective.command.createactionitem.CreateActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removeactionitem.RemoveActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removereflectionitem.RemoveReflectionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionResult;
import com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus.UpdateActionItemStatusCommandHandler;
import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;
import com.scrumify.scrumify.application.retrospective.model.UserSummaryResult;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.GetSprintRetrospectiveQueryHandler;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.SprintRetrospectiveResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ActionItemGroupListResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ListActionItemsQueryHandler;
import com.scrumify.scrumify.domain.exception.RetrospectiveAlreadySubmittedException;
import com.scrumify.scrumify.domain.exception.RetrospectiveForbiddenException;

class RetrospectiveControllerTests {

    private GetSprintRetrospectiveQueryHandler getHandler;
    private SubmitReflectionCommandHandler submitHandler;
    private RemoveReflectionItemCommandHandler removeItemHandler;
    private CreateActionItemCommandHandler createActionHandler;
    private RemoveActionItemCommandHandler removeActionHandler;
    private CompleteRetrospectiveCommandHandler completeHandler;
    private ListActionItemsQueryHandler listActionItemsHandler;
    private UpdateActionItemStatusCommandHandler updateActionStatusHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getHandler = mock(GetSprintRetrospectiveQueryHandler.class);
        submitHandler = mock(SubmitReflectionCommandHandler.class);
        removeItemHandler = mock(RemoveReflectionItemCommandHandler.class);
        createActionHandler = mock(CreateActionItemCommandHandler.class);
        removeActionHandler = mock(RemoveActionItemCommandHandler.class);
        completeHandler = mock(CompleteRetrospectiveCommandHandler.class);
        listActionItemsHandler = mock(ListActionItemsQueryHandler.class);
        updateActionStatusHandler = mock(UpdateActionItemStatusCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new RetrospectiveController(
                        getHandler,
                        submitHandler,
                        removeItemHandler,
                        createActionHandler,
                        removeActionHandler,
                        completeHandler,
                        listActionItemsHandler,
                        updateActionStatusHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void retrospectiveEndpoints_returnExpectedStatusesAndPayloads() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        UUID retroId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-11T10:00:00Z");

        when(getHandler.handle(any())).thenReturn(new SprintRetrospectiveResult(
                retroId, projectId, sprintId, "Sprint 4", "COLLECTING",
                new SubmissionProgressResult(2, 2, true), true,
                List.of(), List.of(), null, null));

        mockMvc.perform(get("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective", projectId, sprintId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(retroId.toString()))
                .andExpect(jsonPath("$.submissionProgress.allSubmitted").value(true));

        when(submitHandler.handle(any())).thenReturn(new SubmitReflectionResult(
                retroId, "COLLECTING", new SubmissionProgressResult(1, 2, false), now));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/submissions",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"wentWell":["Good standups"],"needsImprovement":["Late PRs"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.retrospectiveId").value(retroId.toString()));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/submissions",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"wentWell":[],"needsImprovement":["x"]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        doThrow(new RetrospectiveAlreadySubmittedException()).when(submitHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/submissions",
                        projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"wentWell":["a"],"needsImprovement":["b"]}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("retrospective.submission.already_submitted"));

        mockMvc.perform(delete("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/items/{itemId}",
                        projectId, sprintId, itemId))
                .andExpect(status().isNoContent());
        verify(removeItemHandler).handle(any());

        when(createActionHandler.handle(any())).thenReturn(new ActionItemResult(
                actionId, "Set SLA", null, new UserSummaryResult(userId, "Alex"),
                null, "OPEN", null, now, now));
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/items/{itemId}/action-items",
                        projectId, sprintId, itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Set SLA","assigneeId":"%s"}
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(actionId.toString()));

        mockMvc.perform(delete("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/action-items/{actionId}",
                        projectId, sprintId, actionId))
                .andExpect(status().isNoContent());
        verify(removeActionHandler).handle(any());

        when(completeHandler.handle(any())).thenReturn(new RetrospectiveStatusResult(retroId, "COMPLETED", now));
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/complete",
                        projectId, sprintId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        when(listActionItemsHandler.handle(any())).thenReturn(new ActionItemGroupListResult(
                new ActionItemGroupListResult.ActionItemCountsResult(1, 1, 0), List.of()));
        mockMvc.perform(get("/api/v1/projects/{projectId}/retrospective/action-items", projectId)
                        .param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.counts.open").value(1));

        when(updateActionStatusHandler.handle(any())).thenReturn(new ActionItemResult(
                actionId, "Set SLA", null, new UserSummaryResult(userId, "Alex"),
                null, "DONE", now, now, now));
        mockMvc.perform(patch("/api/v1/projects/{projectId}/retrospective/action-items/{actionId}",
                        projectId, actionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"DONE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        doThrow(new RetrospectiveForbiddenException()).when(completeHandler).handle(any());
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/retrospective/complete",
                        projectId, sprintId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("retrospective.access.forbidden"));
    }
}
