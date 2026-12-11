package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommandHandler;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.StarterGuidelineDismissResult;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQueryHandler;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQueryResult;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.domain.exception.ProjectForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class GuidanceControllerTests {

    private GetGuidanceQueryHandler getGuidanceQueryHandler;
    private DismissStarterGuidelineCommandHandler dismissStarterGuidelineCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        getGuidanceQueryHandler = mock(GetGuidanceQueryHandler.class);
        dismissStarterGuidelineCommandHandler = mock(DismissStarterGuidelineCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new GuidanceController(
                        getGuidanceQueryHandler,
                        dismissStarterGuidelineCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void starterAndDismiss_returnExpectedResponsesAndErrors() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-10T10:00:00Z");

        var starter = new GetGuidanceQueryResult.StarterResult(
                projectId, false, null, false, true, 1, 4,
                List.of(new GetGuidanceQueryResult.StarterStepResult(
                        "CREATE_PROJECT", "Create Project", "Initialized.", true)));
        var detect = new GetGuidanceQueryResult.DetectResult(projectId, true, 0, List.of());

        when(getGuidanceQueryHandler.handle(argThat(q -> q != null && q.projectId().equals(projectId))))
                .thenReturn(new GetGuidanceQueryResult(projectId, starter, detect));

        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.starter.visible").value(true))
                .andExpect(jsonPath("$.detect.healthy").value(true));

        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance/starter", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.visible").value(true))
                .andExpect(jsonPath("$.completedStepsCount").value(1))
                .andExpect(jsonPath("$.steps[0].key").value("CREATE_PROJECT"));

        when(dismissStarterGuidelineCommandHandler.handle(argThat(c -> c != null && c.projectId().equals(projectId))))
                .thenReturn(new StarterGuidelineDismissResult(projectId, userId, true, now));
        mockMvc.perform(post("/api/v1/projects/{projectId}/guidance/starter/dismiss", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dismissed").value(true))
                .andExpect(jsonPath("$.userId").value(userId.toString()));

        UUID forbiddenId = UUID.randomUUID();
        when(getGuidanceQueryHandler.handle(argThat(q -> q != null && q.projectId().equals(forbiddenId))))
                .thenThrow(new ProjectForbiddenException());
        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance/starter", forbiddenId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("guidance.project.forbidden"));

        UUID missingId = UUID.randomUUID();
        when(getGuidanceQueryHandler.handle(argThat(q -> q != null && q.projectId().equals(missingId))))
                .thenThrow(new ProjectNotFoundException());
        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance/starter", missingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("core.project.not_found"));
    }

    @Test
    void warnings_forwardsScopeAndEntityIdAndValidatesScope() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();

        var starter = new GetGuidanceQueryResult.StarterResult(
                projectId, false, null, false, true, 1, 4, List.of());
        var detect = new GetGuidanceQueryResult.DetectResult(
                projectId, false, 1,
                List.of(new GetGuidanceQueryResult.RecommendationResult(
                        "PBI_NO_CHILD_TASKS", "WARNING", "PBI", pbiId,
                        "SCRUM-12", "Add board", "Sprint PBI has no child Tasks")));

        when(getGuidanceQueryHandler.handle(any()))
                .thenReturn(new GetGuidanceQueryResult(projectId, starter, detect));

        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance/warnings", projectId)
                        .param("scope", "PBI")
                        .param("entityId", pbiId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthy").value(false))
                .andExpect(jsonPath("$.activeWarningsCount").value(1))
                .andExpect(jsonPath("$.items[0].ruleCode").value("PBI_NO_CHILD_TASKS"))
                .andExpect(jsonPath("$.items[0].severity").value("WARNING"))
                .andExpect(jsonPath("$.items[0].targetType").value("PBI"));

        verify(getGuidanceQueryHandler).handle(argThat(q ->
                q.projectId().equals(projectId)
                        && q.context() == GuidanceContext.PBI
                        && pbiId.equals(q.entityId())));

        mockMvc.perform(get("/api/v1/projects/{projectId}/guidance/warnings", projectId)
                        .param("scope", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
