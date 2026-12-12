package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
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
import com.scrumify.scrumify.application.common.model.PaginationResult;
import com.scrumify.scrumify.application.scrum.command.createpbi.CreatePbiCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatepbi.UpdatePbiCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailpbi.DetailPbiQueryHandler;
import com.scrumify.scrumify.application.scrum.query.detailpbi.PbiDetailResult;
import com.scrumify.scrumify.application.scrum.query.detailpbi.PbiLinkItemResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.BacklogResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.ListPbiQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.domain.exception.PbiLockedException;

class PbiControllerTests {

    private ListPbiQueryHandler listPbiQueryHandler;
    private DetailPbiQueryHandler detailPbiQueryHandler;
    private CreatePbiCommandHandler createPbiCommandHandler;
    private UpdatePbiCommandHandler updatePbiCommandHandler;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        listPbiQueryHandler = mock(ListPbiQueryHandler.class);
        detailPbiQueryHandler = mock(DetailPbiQueryHandler.class);
        createPbiCommandHandler = mock(CreatePbiCommandHandler.class);
        updatePbiCommandHandler = mock(UpdatePbiCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new PbiController(
                        listPbiQueryHandler,
                        detailPbiQueryHandler,
                        createPbiCommandHandler,
                        updatePbiCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void list_returns200WithBacklogAndPagination() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID backlogId = UUID.randomUUID();
        when(listPbiQueryHandler.handle(any()))
                .thenReturn(new BacklogResult(backlogId, projectId, List.of(), PaginationResult.of(1, 20, 0)));

        mockMvc.perform(get("/api/v1/projects/{projectId}/pbis", projectId)
                        .param("status", "TODO")
                        .param("unassignedEpic", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(backlogId.toString()))
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.pbis").isArray())
                .andExpect(jsonPath("$.pagination.page").value(1))
                .andExpect(jsonPath("$.pagination.size").value(20))
                .andExpect(jsonPath("$.pagination.total").value(0))
                .andExpect(jsonPath("$.pagination.totalPages").value(0));

        verify(listPbiQueryHandler).handle(argThat(q -> q.unassignedEpic() && !q.pageIgnore()));

        when(listPbiQueryHandler.handle(any()))
                .thenReturn(new BacklogResult(backlogId, projectId, List.of(), null));
        mockMvc.perform(get("/api/v1/projects/{projectId}/pbis", projectId)
                        .param("pageIgnore", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination").doesNotExist());

        verify(listPbiQueryHandler).handle(argThat(q -> q.pageIgnore() && q.page() == 1 && q.size() == 20));
    }

    @Test
    void list_withInvalidStatusOrPagination_returns400ValidationError() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{projectId}/pbis", UUID.randomUUID())
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/projects/{projectId}/pbis", UUID.randomUUID())
                        .param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/projects/{projectId}/pbis", UUID.randomUUID())
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void create_withValidBody_returns201() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID backlogId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-28T00:00:00Z");

        when(createPbiCommandHandler.handle(any())).thenReturn(new PbiResult(
                pbiId, "SCRUM-1", backlogId, null, null, null,
                "Add board", null, "TODO", "MEDIUM", 5,
                new PbiResult.UserSummaryResult(userId, "Alex"), now, now, null, false, null));

        mockMvc.perform(post("/api/v1/projects/{projectId}/pbis", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Add board","storyPoints":5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(pbiId.toString()))
                .andExpect(jsonPath("$.code").value("SCRUM-1"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.createdBy.id").value(userId.toString()))
                .andExpect(jsonPath("$.createdBy.name").value("Alex"));
    }

    @Test
    void create_withInvalidBody_returns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/projects/{projectId}/pbis", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","storyPoints":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void detail_returns200() throws Exception {
        UUID pbiId = UUID.randomUUID();
        UUID backlogId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-28T00:00:00Z");

        PbiResult pbiResult = new PbiResult(
                pbiId, "SCRUM-2", backlogId, null, null, null,
                "Detail", null, "INPROGRESS", "HIGH", 3,
                new PbiResult.UserSummaryResult(userId, "Alex"), now, now, null, false, null);
        UUID linkedId = UUID.randomUUID();
        when(detailPbiQueryHandler.handle(any())).thenReturn(new PbiDetailResult(
                pbiResult,
                List.of(),
                List.of(),
                List.of(new PbiLinkItemResult(
                        UUID.randomUUID(),
                        "OUTGOING",
                        new PbiLinkItemResult.LinkedPbiSummaryResult(
                                linkedId, "SCRUM-1", "Old PBI", "DONE", true),
                        now))));

        mockMvc.perform(get("/api/v1/pbis/{pbiId}", pbiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pbi.id").value(pbiId.toString()))
                .andExpect(jsonPath("$.pbi.isLocked").value(false))
                .andExpect(jsonPath("$.pbi.createdBy.id").value(userId.toString()))
                .andExpect(jsonPath("$.tasks").isArray())
                .andExpect(jsonPath("$.comments").isArray())
                .andExpect(jsonPath("$.linkedPbis[0].direction").value("OUTGOING"))
                .andExpect(jsonPath("$.linkedPbis[0].pbi.isLocked").value(true));
    }

    @Test
    void update_tracksExplicitNullVsOmittedFields() throws Exception {
        UUID pbiId = UUID.randomUUID();
        UUID backlogId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-11-28T00:00:00Z");

        when(updatePbiCommandHandler.handle(any())).thenReturn(new PbiResult(
                pbiId, "SCRUM-2", backlogId, null, null, null,
                "Detail", null, "DONE", "HIGH", 3,
                new PbiResult.UserSummaryResult(userId, "Alex"), now, now, null, false, null));

        UUID targetId = UUID.randomUUID();
        mockMvc.perform(patch("/api/v1/pbis/{pbiId}", pbiId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"epicId":null,"status":"DONE","linkedPbiIds":["%s"]}
                                """.formatted(targetId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        verify(updatePbiCommandHandler).handle(argThat(cmd ->
                cmd.linkedPbiIdsPresent() && cmd.linkedPbiIds().equals(List.of(targetId))));

        when(updatePbiCommandHandler.handle(any())).thenThrow(new PbiLockedException());
        mockMvc.perform(patch("/api/v1/pbis/{pbiId}", pbiId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Blocked"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("scrum.pbi.locked"));

        verify(updatePbiCommandHandler).handle(argThat(cmd ->
                cmd.epicIdPresent()
                        && cmd.epicId() == null
                        && cmd.statusPresent()
                        && !cmd.sprintIdPresent()
                        && !cmd.titlePresent()));
    }
}
