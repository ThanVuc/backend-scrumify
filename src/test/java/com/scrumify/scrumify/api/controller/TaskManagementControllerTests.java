package com.scrumify.scrumify.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import com.scrumify.scrumify.application.common.model.PaginationResult;
import com.scrumify.scrumify.application.scrum.command.createchecklist.ChecklistResult;
import com.scrumify.scrumify.application.scrum.command.createchecklist.CreateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createtask.CreateTaskCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.command.deletechecklist.DeleteChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletecomment.DeleteCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deleteworklog.DeleteWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatetask.UpdateTaskCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.query.detailtask.DetailTaskQueryHandler;
import com.scrumify.scrumify.application.scrum.query.detailtask.TaskDetailResult;
import com.scrumify.scrumify.application.scrum.query.listchecklist.ListChecklistQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listcomment.ListCommentQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.query.listpbicomment.ListPbiCommentQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listtask.ListTaskQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskListResult;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskSort;
import com.scrumify.scrumify.application.scrum.query.listworklog.ListWorklogQueryHandler;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.domain.exception.CommentForbiddenException;
import com.scrumify.scrumify.domain.exception.FieldValidationException;

class TaskManagementControllerTests {

    private CreateTaskCommandHandler createTaskCommandHandler;
    private ListTaskQueryHandler listTaskQueryHandler;
    private DetailTaskQueryHandler detailTaskQueryHandler;
    private UpdateTaskCommandHandler updateTaskCommandHandler;

    private CreateChecklistCommandHandler createChecklistCommandHandler;
    private ListChecklistQueryHandler listChecklistQueryHandler;
    private UpdateChecklistCommandHandler updateChecklistCommandHandler;
    private DeleteChecklistCommandHandler deleteChecklistCommandHandler;

    private CreatePbiCommentCommandHandler createPbiCommentCommandHandler;
    private ListPbiCommentQueryHandler listPbiCommentQueryHandler;
    private CreateCommentCommandHandler createCommentCommandHandler;
    private ListCommentQueryHandler listCommentQueryHandler;
    private UpdateCommentCommandHandler updateCommentCommandHandler;
    private DeleteCommentCommandHandler deleteCommentCommandHandler;

    private CreateWorklogCommandHandler createWorklogCommandHandler;
    private ListWorklogQueryHandler listWorklogQueryHandler;
    private UpdateWorklogCommandHandler updateWorklogCommandHandler;
    private DeleteWorklogCommandHandler deleteWorklogCommandHandler;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createTaskCommandHandler = mock(CreateTaskCommandHandler.class);
        listTaskQueryHandler = mock(ListTaskQueryHandler.class);
        detailTaskQueryHandler = mock(DetailTaskQueryHandler.class);
        updateTaskCommandHandler = mock(UpdateTaskCommandHandler.class);

        createChecklistCommandHandler = mock(CreateChecklistCommandHandler.class);
        listChecklistQueryHandler = mock(ListChecklistQueryHandler.class);
        updateChecklistCommandHandler = mock(UpdateChecklistCommandHandler.class);
        deleteChecklistCommandHandler = mock(DeleteChecklistCommandHandler.class);

        createPbiCommentCommandHandler = mock(CreatePbiCommentCommandHandler.class);
        listPbiCommentQueryHandler = mock(ListPbiCommentQueryHandler.class);
        createCommentCommandHandler = mock(CreateCommentCommandHandler.class);
        listCommentQueryHandler = mock(ListCommentQueryHandler.class);
        updateCommentCommandHandler = mock(UpdateCommentCommandHandler.class);
        deleteCommentCommandHandler = mock(DeleteCommentCommandHandler.class);

        createWorklogCommandHandler = mock(CreateWorklogCommandHandler.class);
        listWorklogQueryHandler = mock(ListWorklogQueryHandler.class);
        updateWorklogCommandHandler = mock(UpdateWorklogCommandHandler.class);
        deleteWorklogCommandHandler = mock(DeleteWorklogCommandHandler.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new TaskController(createTaskCommandHandler, listTaskQueryHandler, detailTaskQueryHandler, updateTaskCommandHandler),
                        new ChecklistController(createChecklistCommandHandler, listChecklistQueryHandler, updateChecklistCommandHandler, deleteChecklistCommandHandler),
                        new CommentController(createPbiCommentCommandHandler, listPbiCommentQueryHandler, createCommentCommandHandler, listCommentQueryHandler, updateCommentCommandHandler, deleteCommentCommandHandler),
                        new WorklogController(createWorklogCommandHandler, listWorklogQueryHandler, updateWorklogCommandHandler, deleteWorklogCommandHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void task_createListDetailUpdateUnderProjectRoute() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-02T00:00:00Z");

        TaskItemResult item = new TaskItemResult(
                taskId, "SCRUM-15", pbiId, "Board", "SCRUM-1", null, null, null,
                "Implement API", null, "TODO", false, "BUG_FIX", null, null, "HIGH",
                new BigDecimal("4.50"), new BigDecimal("2.50"),
                new PbiResult.UserSummaryResult(userId, "Alex"), now, now, null);

        when(createTaskCommandHandler.handle(any())).thenReturn(item);
        when(listTaskQueryHandler.handle(any()))
                .thenReturn(new TaskListResult(List.of(item), PaginationResult.of(1, 20, 1)));
        when(detailTaskQueryHandler.handle(any()))
                .thenReturn(new TaskDetailResult(item, List.of(), List.of(), List.of()));
        when(updateTaskCommandHandler.handle(any())).thenReturn(item);

        mockMvc.perform(post("/api/v1/projects/{projectId}/tasks", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Implement API","pbiId":"%s","workType":"BUG_FIX","priority":"HIGH","estimatedTimeHour":4.50}
                                """.formatted(pbiId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(taskId.toString()))
                .andExpect(jsonPath("$.code").value("SCRUM-15"))
                .andExpect(jsonPath("$.workType").value("BUG_FIX"))
                .andExpect(jsonPath("$.loggedHours").value(2.50))
                .andExpect(jsonPath("$.position").doesNotExist());

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("search", "board")
                        .param("workType", "BUG_FIX")
                        .param("sort", "position"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(taskId.toString()))
                .andExpect(jsonPath("$.items[0].workType").value("BUG_FIX"))
                .andExpect(jsonPath("$.items[0].loggedHours").value(2.50))
                .andExpect(jsonPath("$.pagination.page").value(1))
                .andExpect(jsonPath("$.pagination.size").value(20))
                .andExpect(jsonPath("$.pagination.total").value(1))
                .andExpect(jsonPath("$.pagination.totalPages").value(1));

        verify(listTaskQueryHandler).handle(argThat(q ->
                q.projectId().equals(projectId)
                        && "board".equals(q.search())
                        && q.workType() == TaskWorkType.BUG_FIX
                        && q.sort() == TaskSort.POSITION_ASC
                        && q.page() == 1
                        && q.size() == 20
                        && !q.pageIgnore()));

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("workType", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        when(listTaskQueryHandler.handle(any())).thenReturn(new TaskListResult(List.of(item), null));
        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("pageIgnore", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination").doesNotExist());

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("sort", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.id").value(taskId.toString()))
                .andExpect(jsonPath("$.checklists").isArray())
                .andExpect(jsonPath("$.worklogs").isArray())
                .andExpect(jsonPath("$.comments").isArray());

        mockMvc.perform(patch("/api/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assigneeId":null,"status":"INPROGRESS"}
                                """))
                .andExpect(status().isOk());

        verify(updateTaskCommandHandler).handle(argThat(cmd ->
                cmd.projectId().equals(projectId)
                        && cmd.assigneeIdPresent() && cmd.assigneeId() == null
                        && cmd.statusPresent() && !cmd.titlePresent()
                        && !cmd.moveBelowTaskIdPresent()));

        mockMvc.perform(patch("/api/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"moveBelowTaskId":null}
                                """))
                .andExpect(status().isOk());

        verify(updateTaskCommandHandler).handle(argThat(cmd ->
                cmd.moveBelowTaskIdPresent() && cmd.moveBelowTaskId() == null));

        when(updateTaskCommandHandler.handle(any()))
                .thenThrow(new FieldValidationException("moveBelowTaskId", "moveBelowTaskId must not equal taskId"));
        mockMvc.perform(patch("/api/v1/projects/{projectId}/tasks/{taskId}", projectId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"moveBelowTaskId":"%s"}
                                """.formatted(taskId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("moveBelowTaskId"));
    }

    @Test
    void checklistCommentPbiCommentWorklog_endpointsAnd403() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-02T00:00:00Z");

        when(createChecklistCommandHandler.handle(any()))
                .thenReturn(new ChecklistResult(id, taskId, "Step 1", false, now, now));
        mockMvc.perform(post("/api/v1/tasks/{taskId}/checklists", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Step 1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isDone").value(false));

        when(createPbiCommentCommandHandler.handle(any()))
                .thenReturn(new CommentResult(id, pbiId, null, userId, "Alex", "PBI note", now, now));
        mockMvc.perform(post("/api/v1/pbis/{pbiId}/comments", pbiId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"PBI note"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pbiId").value(pbiId.toString()))
                .andExpect(jsonPath("$.taskId").doesNotExist());

        when(listPbiCommentQueryHandler.handle(pbiId))
                .thenReturn(List.of(new CommentResult(id, pbiId, null, userId, "Alex", "PBI note", now, now)));
        mockMvc.perform(get("/api/v1/pbis/{pbiId}/comments", pbiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].pbiId").value(pbiId.toString()));

        when(updateCommentCommandHandler.handle(any())).thenThrow(new CommentForbiddenException());
        mockMvc.perform(patch("/api/v1/comments/{commentId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"Edit"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("core.comment.insufficient_permission"));

        LocalDate logDate = LocalDate.of(2026, 12, 7);
        when(createWorklogCommandHandler.handle(any()))
                .thenReturn(new WorklogResult(id, taskId, userId, new BigDecimal("1.50"), logDate, "Work", now, now));
        mockMvc.perform(post("/api/v1/tasks/{taskId}/worklogs", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assigneeId":"%s","timeHours":1.50,"logDate":"2026-12-07","description":"Work"}
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.timeHours").value(1.50))
                .andExpect(jsonPath("$.logDate").value("2026-12-07"));

        mockMvc.perform(post("/api/v1/tasks/{taskId}/worklogs", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assigneeId":"%s","timeHours":1.50}
                                """.formatted(userId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        LocalDate updatedDate = LocalDate.of(2026, 12, 8);
        when(updateWorklogCommandHandler.handle(any()))
                .thenReturn(new WorklogResult(id, taskId, userId, new BigDecimal("1.50"), updatedDate, "Work", now, now));
        mockMvc.perform(patch("/api/v1/worklogs/{worklogId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"logDate":"2026-12-08"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logDate").value("2026-12-08"));
        verify(updateWorklogCommandHandler).handle(argThat(cmd ->
                cmd.logDatePresent() && updatedDate.equals(cmd.logDate()) && !cmd.timeHoursPresent()));

        mockMvc.perform(post("/api/v1/tasks/{taskId}/worklogs", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assigneeId":"%s","timeHours":0,"logDate":"2026-12-07"}
                                """.formatted(userId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(delete("/api/v1/worklogs/{worklogId}", id))
                .andExpect(status().isNoContent());
    }
}
