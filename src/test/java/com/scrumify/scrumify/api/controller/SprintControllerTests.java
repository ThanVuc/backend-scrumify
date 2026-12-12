package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintResult;
import com.scrumify.scrumify.application.scrum.command.createsprint.CreateSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.command.updatesprint.UpdateSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusAction;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusResult;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.UpdateSprintStatusCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailsprint.DetailSprintQueryHandler;
import com.scrumify.scrumify.application.scrum.query.detailsprint.SprintDetailResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.query.listsprint.ListSprintQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listsprint.SprintListResult;
import com.scrumify.scrumify.domain.exception.SprintActiveAlreadyExistsException;

class SprintControllerTests {

    private CreateSprintCommandHandler createSprintCommandHandler;
    private ListSprintQueryHandler listSprintQueryHandler;
    private DetailSprintQueryHandler detailSprintQueryHandler;
    private UpdateSprintCommandHandler updateSprintCommandHandler;
    private AddPbiToSprintCommandHandler addPbiToSprintCommandHandler;
    private UpdateSprintStatusCommandHandler updateSprintStatusCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createSprintCommandHandler = mock(CreateSprintCommandHandler.class);
        listSprintQueryHandler = mock(ListSprintQueryHandler.class);
        detailSprintQueryHandler = mock(DetailSprintQueryHandler.class);
        updateSprintCommandHandler = mock(UpdateSprintCommandHandler.class);
        addPbiToSprintCommandHandler = mock(AddPbiToSprintCommandHandler.class);
        updateSprintStatusCommandHandler = mock(UpdateSprintStatusCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new SprintController(
                        createSprintCommandHandler,
                        listSprintQueryHandler,
                        detailSprintQueryHandler,
                        updateSprintCommandHandler,
                        addPbiToSprintCommandHandler,
                        updateSprintStatusCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void create_returns201AndValidatesDateRange() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-04T00:00:00Z");

        when(createSprintCommandHandler.handle(any())).thenReturn(new SprintResult(
                sprintId, projectId, "SCRUM-20", "Sprint 1", "Goal", "PLANNED",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 27), null,
                new SprintResult.UserSummaryResult(userId, "Alex"), now, now));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sprint 1","goal":"Goal","startDate":"2026-11-16","endDate":"2026-11-27"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(sprintId.toString()))
                .andExpect(jsonPath("$.code").value("SCRUM-20"))
                .andExpect(jsonPath("$.status").value("PLANNED"));

        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bad","startDate":"2026-11-27","endDate":"2026-11-16"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void list_forwardsFiltersAndEmitsExactLldFields() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID epicId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-04T00:00:00Z");

        SprintResult sprint = new SprintResult(
                sprintId, projectId, "SCRUM-20", "Sprint 1", null, "ACTIVE",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 27), null,
                new SprintResult.UserSummaryResult(userId, "Alex"), now, now);
        when(listSprintQueryHandler.handle(any())).thenReturn(new SprintListResult(
                List.of(new SprintListResult.SprintListItemResult(sprint, 4, 13, 8)),
                new SprintListResult.SprintStatisticResult(8, 10.5, 3, 13.0)));

        mockMvc.perform(get("/api/v1/projects/{projectId}/sprints", projectId)
                        .param("pbiId", pbiId.toString())
                        .param("epicId", epicId.toString())
                        .param("search", "sprint"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].pBIsCount").value(4))
                .andExpect(jsonPath("$.items[0].sPCount").value(13))
                .andExpect(jsonPath("$.items[0].resolvedSP").value(8))
                .andExpect(jsonPath("$.statistic.activeVelocity").value(8))
                .andExpect(jsonPath("$.statistic.pace").value(10.5))
                .andExpect(jsonPath("$.statistic.completedPBIsCount").value(3))
                .andExpect(jsonPath("$.statistic.avgCommitment").value(13.0));

        verify(listSprintQueryHandler).handle(argThat(q ->
                q.projectId().equals(projectId)
                        && pbiId.equals(q.pbiId())
                        && epicId.equals(q.epicId())
                        && "sprint".equals(q.search())));
    }

    @Test
    void detailUpdateAddPbisAndStatusEndpoints() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID backlogId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-04T00:00:00Z");

        SprintResult sprint = new SprintResult(
                sprintId, projectId, "SCRUM-20", "Sprint 1", "Goal", "COMPLETED",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 27), now,
                new SprintResult.UserSummaryResult(userId, "Alex"), now, now);

        when(detailSprintQueryHandler.handle(any())).thenReturn(new SprintDetailResult(sprint));
        mockMvc.perform(get("/api/v1/projects/{projectId}/sprints/{sprintId}", projectId, sprintId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sprint.id").value(sprintId.toString()));

        when(updateSprintCommandHandler.handle(any())).thenReturn(sprint);
        mockMvc.perform(patch("/api/v1/projects/{projectId}/sprints/{sprintId}", projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"goal":"Updated"}
                                """))
                .andExpect(status().isOk());
        verify(updateSprintCommandHandler).handle(argThat(cmd ->
                cmd.goalPresent() && !cmd.namePresent() && !cmd.startDatePresent()));

        when(addPbiToSprintCommandHandler.handle(any()))
                .thenReturn(new AddPbiToSprintResult(sprintId, List.of(pbiId), now));
        mockMvc.perform(post("/api/v1/projects/{projectId}/sprints/{sprintId}/pbis", projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pbis":["%s"]}
                                """.formatted(pbiId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sprintId").value(sprintId.toString()))
                .andExpect(jsonPath("$.pbis[0]").value(pbiId.toString()));

        PbiResult donePbi = new PbiResult(
                pbiId, "SCRUM-12", backlogId, null, null,
                new PbiResult.SprintSummaryResult(sprintId, "Sprint 1", "COMPLETED"),
                "Done PBI", null, "DONE", "HIGH", 5,
                new PbiResult.UserSummaryResult(userId, "Alex"), now, now, null, true, now);
        when(updateSprintStatusCommandHandler.handle(any()))
                .thenReturn(new SprintStatusResult(sprint, List.of(donePbi), List.of()));
        mockMvc.perform(patch("/api/v1/projects/{projectId}/sprints/{sprintId}/status", projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"action":"COMPLETE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.donePbis[0].code").value("SCRUM-12"))
                .andExpect(jsonPath("$.unfinishedPbis").isArray());
        verify(updateSprintStatusCommandHandler).handle(argThat(cmd ->
                cmd.action() == SprintStatusAction.COMPLETE));

        when(updateSprintStatusCommandHandler.handle(any())).thenThrow(new SprintActiveAlreadyExistsException());
        mockMvc.perform(patch("/api/v1/projects/{projectId}/sprints/{sprintId}/status", projectId, sprintId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"action":"START"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("core.sprint.active_already_exists"));
    }
}
