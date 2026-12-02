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
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.scrumify.scrumify.api.advice.GlobalExceptionHandler;
import com.scrumify.scrumify.application.scrum.command.createepic.CreateEpicCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.command.updateepic.UpdateEpicCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailepic.DetailEpicQueryHandler;
import com.scrumify.scrumify.application.scrum.query.detailepic.EpicDetailResult;
import com.scrumify.scrumify.application.scrum.query.listepic.EpicListResult;
import com.scrumify.scrumify.application.scrum.query.listepic.ListEpicQueryHandler;

class EpicControllerTests {

    private CreateEpicCommandHandler createEpicCommandHandler;
    private ListEpicQueryHandler listEpicQueryHandler;
    private DetailEpicQueryHandler detailEpicQueryHandler;
    private UpdateEpicCommandHandler updateEpicCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createEpicCommandHandler = mock(CreateEpicCommandHandler.class);
        listEpicQueryHandler = mock(ListEpicQueryHandler.class);
        detailEpicQueryHandler = mock(DetailEpicQueryHandler.class);
        updateEpicCommandHandler = mock(UpdateEpicCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new EpicController(
                        createEpicCommandHandler,
                        listEpicQueryHandler,
                        detailEpicQueryHandler,
                        updateEpicCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void create_withValidBody_returns201() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID epicId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-29T00:00:00Z");

        when(createEpicCommandHandler.handle(any())).thenReturn(new EpicResult(
                epicId, projectId, "SCRUM-10", "Sprint planning", "Planning features",
                new EpicResult.UserSummaryResult(userId, "Alex"), now, now, null));

        mockMvc.perform(post("/api/v1/projects/{projectId}/epics", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sprint planning","description":"Planning features"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(epicId.toString()))
                .andExpect(jsonPath("$.code").value("SCRUM-10"))
                .andExpect(jsonPath("$.createdBy.id").value(userId.toString()))
                .andExpect(jsonPath("$.createdBy.name").value("Alex"));
    }

    @Test
    void create_withBlankName_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/projects/{projectId}/epics", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void list_returns200WithStatistics() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID epicId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-29T00:00:00Z");

        when(listEpicQueryHandler.handle(any())).thenReturn(new EpicListResult(
                List.of(new EpicListResult.EpicListItemResult(
                        epicId, projectId, "SCRUM-10", "Sprint planning", null,
                        new EpicListResult.EpicItemStatisticResult(2, 1, 50),
                        new EpicResult.UserSummaryResult(userId, "Alex"), now, now, null)),
                new EpicListResult.EpicStatisticResult(1, 4, 50)));

        mockMvc.perform(get("/api/v1/projects/{projectId}/epics", projectId)
                        .param("search", "planning"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].code").value("SCRUM-10"))
                .andExpect(jsonPath("$.items[0].statistic.completionPercentage").value(50))
                .andExpect(jsonPath("$.statistic.totalEpics").value(1))
                .andExpect(jsonPath("$.statistic.overallCompletion").value(50));

        verify(listEpicQueryHandler).handle(argThat(q ->
                q.projectId().equals(projectId) && "planning".equals(q.search())));
    }

    @Test
    void detail_returns200WithoutAssignee() throws Exception {
        UUID epicId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-29T00:00:00Z");

        when(detailEpicQueryHandler.handle(any())).thenReturn(new EpicDetailResult(
                epicId, projectId, "SCRUM-10", "Sprint planning", null,
                List.of(new EpicDetailResult.EpicBacklogItemResult(
                        pbiId, "Add Sprint board", "TODO", "SCRUM-12", 5)),
                new EpicResult.UserSummaryResult(userId, "Alex"), now, now, null));

        mockMvc.perform(get("/api/v1/epics/{epicId}", epicId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(epicId.toString()))
                .andExpect(jsonPath("$.backlogItems[0].code").value("SCRUM-12"))
                .andExpect(jsonPath("$.backlogItems[0].assignee").doesNotExist())
                .andExpect(jsonPath("$.createdBy.name").value("Alex"));
    }

    @Test
    void update_tracksPresenceAndEmptyPbisList() throws Exception {
        UUID epicId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-29T00:00:00Z");

        when(updateEpicCommandHandler.handle(any())).thenReturn(new EpicResult(
                epicId, projectId, "SCRUM-10", "Updated", null,
                new EpicResult.UserSummaryResult(userId, "Alex"), now, now, null));

        mockMvc.perform(patch("/api/v1/epics/{epicId}", epicId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated","pbis":[]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));

        verify(updateEpicCommandHandler).handle(argThat(cmd ->
                cmd.namePresent()
                        && "Updated".equals(cmd.name())
                        && !cmd.descriptionPresent()
                        && cmd.pbisPresent()
                        && cmd.pbis().isEmpty()));
    }
}
