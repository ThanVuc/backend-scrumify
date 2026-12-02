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

import com.scrumify.scrumify.api.dto.request.checklist.CreateChecklistRequest;
import com.scrumify.scrumify.api.dto.request.checklist.UpdateChecklistRequest;
import com.scrumify.scrumify.api.dto.response.checklist.ChecklistListResponse;
import com.scrumify.scrumify.api.dto.response.checklist.ChecklistResponse;
import com.scrumify.scrumify.api.mapper.ChecklistMapper;
import com.scrumify.scrumify.application.scrum.command.createchecklist.CreateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletechecklist.DeleteChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.query.listchecklist.ListChecklistQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class ChecklistController {
    private final CreateChecklistCommandHandler createChecklistCommandHandler;
    private final ListChecklistQueryHandler listChecklistQueryHandler;
    private final UpdateChecklistCommandHandler updateChecklistCommandHandler;
    private final DeleteChecklistCommandHandler deleteChecklistCommandHandler;

    public ChecklistController(
            CreateChecklistCommandHandler createChecklistCommandHandler,
            ListChecklistQueryHandler listChecklistQueryHandler,
            UpdateChecklistCommandHandler updateChecklistCommandHandler,
            DeleteChecklistCommandHandler deleteChecklistCommandHandler) {
        this.createChecklistCommandHandler = createChecklistCommandHandler;
        this.listChecklistQueryHandler = listChecklistQueryHandler;
        this.updateChecklistCommandHandler = updateChecklistCommandHandler;
        this.deleteChecklistCommandHandler = deleteChecklistCommandHandler;
    }

    @PostMapping("/tasks/{taskId}/checklists")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public ChecklistResponse create(
            @PathVariable UUID taskId,
            @Valid @RequestBody CreateChecklistRequest request) {
        var result = createChecklistCommandHandler.handle(
                ChecklistMapper.toCreateChecklistCommand(taskId, request));
        return ChecklistMapper.toChecklistResponse(result);
    }

    @GetMapping("/tasks/{taskId}/checklists")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ChecklistListResponse list(@PathVariable UUID taskId) {
        var results = listChecklistQueryHandler.handle(taskId);
        return ChecklistMapper.toChecklistListResponse(results);
    }

    @PatchMapping("/checklists/{checklistId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ChecklistResponse update(
            @PathVariable UUID checklistId,
            @Valid @RequestBody UpdateChecklistRequest request) {
        var result = updateChecklistCommandHandler.handle(
                ChecklistMapper.toUpdateChecklistCommand(checklistId, request));
        return ChecklistMapper.toChecklistResponse(result);
    }

    @DeleteMapping("/checklists/{checklistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MEMBER')")
    public void delete(@PathVariable UUID checklistId) {
        deleteChecklistCommandHandler.handle(checklistId);
    }
}
