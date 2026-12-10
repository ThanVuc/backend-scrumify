package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.task.CreateTaskRequest;
import com.scrumify.scrumify.api.dto.request.task.UpdateTaskRequest;
import com.scrumify.scrumify.api.dto.response.pbi.TaskResponse;
import com.scrumify.scrumify.api.dto.response.task.TaskDetailResponse;
import com.scrumify.scrumify.api.dto.response.task.TaskListResponse;
import com.scrumify.scrumify.api.mapper.TaskMapper;
import com.scrumify.scrumify.application.scrum.command.createtask.CreateTaskCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatetask.UpdateTaskCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailtask.DetailTaskQuery;
import com.scrumify.scrumify.application.scrum.query.detailtask.DetailTaskQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listtask.ListTaskQueryHandler;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
public class TaskController {
    private final CreateTaskCommandHandler createTaskCommandHandler;
    private final ListTaskQueryHandler listTaskQueryHandler;
    private final DetailTaskQueryHandler detailTaskQueryHandler;
    private final UpdateTaskCommandHandler updateTaskCommandHandler;

    public TaskController(
            CreateTaskCommandHandler createTaskCommandHandler,
            ListTaskQueryHandler listTaskQueryHandler,
            DetailTaskQueryHandler detailTaskQueryHandler,
            UpdateTaskCommandHandler updateTaskCommandHandler) {
        this.createTaskCommandHandler = createTaskCommandHandler;
        this.listTaskQueryHandler = listTaskQueryHandler;
        this.detailTaskQueryHandler = detailTaskQueryHandler;
        this.updateTaskCommandHandler = updateTaskCommandHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public TaskResponse create(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateTaskRequest request) {
        var result = createTaskCommandHandler.handle(TaskMapper.toCreateTaskCommand(projectId, request));
        return TaskMapper.toTaskResponse(result);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public TaskListResponse list(
            @PathVariable UUID projectId,
            @RequestParam(required = false) UUID pbiId,
            @RequestParam(required = false) Boolean isDebt,
            @RequestParam(required = false)
            @Pattern(
                    regexp = "^(DEVELOPMENT|BUG_FIX|TESTING|DESIGN|RESEARCH|DOCUMENTATION|DEVOPS|OTHER)$",
                    message = "Work type must be DEVELOPMENT, BUG_FIX, TESTING, DESIGN, RESEARCH, DOCUMENTATION, DEVOPS, or OTHER")
            String workType,
            @RequestParam(required = false)
            @Pattern(regexp = "^(TODO|INPROGRESS|INREVIEW|DONE)$", message = "Status must be TODO, INPROGRESS, INREVIEW, or DONE")
            String status,
            @RequestParam(required = false)
            @Pattern(regexp = "^(LOW|MEDIUM|HIGH|HIGHEST)$", message = "Priority must be LOW, MEDIUM, HIGH, or HIGHEST")
            String priority,
            @RequestParam(required = false) UUID assigneeId,
            @RequestParam(required = false) UUID sprintId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false)
            @Pattern(regexp = "^(position|-position|updatedAt|-updatedAt)$",
                    message = "Sort must be position, -position, updatedAt, or -updatedAt")
            String sort,
            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "Page must be at least 1")
            Integer page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size must not exceed 100")
            Integer size,
            @RequestParam(defaultValue = "false") Boolean pageIgnore) {
        var result = listTaskQueryHandler.handle(
                TaskMapper.toListTaskQuery(
                        projectId, pbiId, isDebt, workType, status, priority, assigneeId, sprintId,
                        search, sort, page, size, pageIgnore));
        return TaskMapper.toTaskListResponse(result);
    }

    @GetMapping("/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public TaskDetailResponse detail(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId) {
        var result = detailTaskQueryHandler.handle(new DetailTaskQuery(projectId, taskId));
        return TaskMapper.toTaskDetailResponse(result);
    }

    @PatchMapping("/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public TaskResponse update(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateTaskRequest request) {
        var result = updateTaskCommandHandler.handle(TaskMapper.toUpdateTaskCommand(projectId, taskId, request));
        return TaskMapper.toTaskResponse(result);
    }
}
