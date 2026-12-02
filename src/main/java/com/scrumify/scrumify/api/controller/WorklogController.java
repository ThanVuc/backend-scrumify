package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.worklog.CreateWorklogRequest;
import com.scrumify.scrumify.api.dto.request.worklog.UpdateWorklogRequest;
import com.scrumify.scrumify.api.dto.response.worklog.WorklogListResponse;
import com.scrumify.scrumify.api.dto.response.worklog.WorklogResponse;
import com.scrumify.scrumify.api.mapper.WorklogMapper;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deleteworklog.DeleteWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.query.listworklog.ListWorklogQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class WorklogController {
    private final CreateWorklogCommandHandler createWorklogCommandHandler;
    private final ListWorklogQueryHandler listWorklogQueryHandler;
    private final UpdateWorklogCommandHandler updateWorklogCommandHandler;
    private final DeleteWorklogCommandHandler deleteWorklogCommandHandler;

    public WorklogController(
            CreateWorklogCommandHandler createWorklogCommandHandler,
            ListWorklogQueryHandler listWorklogQueryHandler,
            UpdateWorklogCommandHandler updateWorklogCommandHandler,
            DeleteWorklogCommandHandler deleteWorklogCommandHandler) {
        this.createWorklogCommandHandler = createWorklogCommandHandler;
        this.listWorklogQueryHandler = listWorklogQueryHandler;
        this.updateWorklogCommandHandler = updateWorklogCommandHandler;
        this.deleteWorklogCommandHandler = deleteWorklogCommandHandler;
    }

    @PostMapping("/tasks/{taskId}/worklogs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public WorklogResponse create(
            @PathVariable UUID taskId,
            @Valid @RequestBody CreateWorklogRequest request) {
        var result = createWorklogCommandHandler.handle(
                WorklogMapper.toCreateWorklogCommand(taskId, request));
        return WorklogMapper.toWorklogResponse(result);
    }

    @GetMapping("/tasks/{taskId}/worklogs")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public WorklogListResponse list(@PathVariable UUID taskId) {
        var results = listWorklogQueryHandler.handle(taskId);
        return WorklogMapper.toWorklogListResponse(results);
    }

    @PatchMapping("/worklogs/{worklogId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public WorklogResponse update(
            @PathVariable UUID worklogId,
            @Valid @RequestBody UpdateWorklogRequest request) {
        var result = updateWorklogCommandHandler.handle(
                WorklogMapper.toUpdateWorklogCommand(worklogId, request));
        return WorklogMapper.toWorklogResponse(result);
    }

    @DeleteMapping("/worklogs/{worklogId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MEMBER')")
    public void delete(@PathVariable UUID worklogId) {
        deleteWorklogCommandHandler.handle(worklogId);
    }
}
