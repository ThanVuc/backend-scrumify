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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.retrospective.CreateActionItemRequest;
import com.scrumify.scrumify.api.dto.request.retrospective.SubmitReflectionRequest;
import com.scrumify.scrumify.api.dto.request.retrospective.UpdateActionItemStatusRequest;
import com.scrumify.scrumify.api.dto.response.retrospective.ActionItemGroupListResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.ActionItemResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.RetrospectiveStatusResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.SprintRetrospectiveResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.SubmitReflectionResponse;
import com.scrumify.scrumify.api.mapper.RetrospectiveMapper;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.CompleteRetrospectiveCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.createactionitem.CreateActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removeactionitem.RemoveActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removereflectionitem.RemoveReflectionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus.UpdateActionItemStatusCommandHandler;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.GetSprintRetrospectiveQueryHandler;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ListActionItemsQueryHandler;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/v1/projects/{projectId}")
public class RetrospectiveController {
    private final GetSprintRetrospectiveQueryHandler getSprintRetrospectiveQueryHandler;
    private final SubmitReflectionCommandHandler submitReflectionCommandHandler;
    private final RemoveReflectionItemCommandHandler removeReflectionItemCommandHandler;
    private final CreateActionItemCommandHandler createActionItemCommandHandler;
    private final RemoveActionItemCommandHandler removeActionItemCommandHandler;
    private final CompleteRetrospectiveCommandHandler completeRetrospectiveCommandHandler;
    private final ListActionItemsQueryHandler listActionItemsQueryHandler;
    private final UpdateActionItemStatusCommandHandler updateActionItemStatusCommandHandler;

    public RetrospectiveController(
            GetSprintRetrospectiveQueryHandler getSprintRetrospectiveQueryHandler,
            SubmitReflectionCommandHandler submitReflectionCommandHandler,
            RemoveReflectionItemCommandHandler removeReflectionItemCommandHandler,
            CreateActionItemCommandHandler createActionItemCommandHandler,
            RemoveActionItemCommandHandler removeActionItemCommandHandler,
            CompleteRetrospectiveCommandHandler completeRetrospectiveCommandHandler,
            ListActionItemsQueryHandler listActionItemsQueryHandler,
            UpdateActionItemStatusCommandHandler updateActionItemStatusCommandHandler) {
        this.getSprintRetrospectiveQueryHandler = getSprintRetrospectiveQueryHandler;
        this.submitReflectionCommandHandler = submitReflectionCommandHandler;
        this.removeReflectionItemCommandHandler = removeReflectionItemCommandHandler;
        this.createActionItemCommandHandler = createActionItemCommandHandler;
        this.removeActionItemCommandHandler = removeActionItemCommandHandler;
        this.completeRetrospectiveCommandHandler = completeRetrospectiveCommandHandler;
        this.listActionItemsQueryHandler = listActionItemsQueryHandler;
        this.updateActionItemStatusCommandHandler = updateActionItemStatusCommandHandler;
    }

    @GetMapping("/sprints/{sprintId}/retrospective")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintRetrospectiveResponse getRetrospective(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId) {
        var result = getSprintRetrospectiveQueryHandler.handle(
                RetrospectiveMapper.toGetQuery(projectId, sprintId));
        return RetrospectiveMapper.toSprintRetrospectiveResponse(result);
    }

    @PostMapping("/sprints/{sprintId}/retrospective/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public SubmitReflectionResponse submitReflection(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @Valid @RequestBody SubmitReflectionRequest request) {
        var result = submitReflectionCommandHandler.handle(
                RetrospectiveMapper.toSubmitCommand(projectId, sprintId, request));
        return RetrospectiveMapper.toSubmitReflectionResponse(result);
    }

    @DeleteMapping("/sprints/{sprintId}/retrospective/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MEMBER')")
    public void removeReflectionItem(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @PathVariable UUID itemId) {
        removeReflectionItemCommandHandler.handle(
                RetrospectiveMapper.toRemoveItemCommand(projectId, sprintId, itemId));
    }

    @PostMapping("/sprints/{sprintId}/retrospective/items/{itemId}/action-items")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public ActionItemResponse createActionItem(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @PathVariable UUID itemId,
            @Valid @RequestBody CreateActionItemRequest request) {
        var result = createActionItemCommandHandler.handle(
                RetrospectiveMapper.toCreateActionItemCommand(projectId, sprintId, itemId, request));
        return RetrospectiveMapper.toActionItemResponse(result);
    }

    @DeleteMapping("/sprints/{sprintId}/retrospective/action-items/{actionItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MEMBER')")
    public void removeActionItem(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @PathVariable UUID actionItemId) {
        removeActionItemCommandHandler.handle(
                RetrospectiveMapper.toRemoveActionItemCommand(projectId, sprintId, actionItemId));
    }

    @PostMapping("/sprints/{sprintId}/retrospective/complete")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public RetrospectiveStatusResponse completeRetrospective(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId) {
        var result = completeRetrospectiveCommandHandler.handle(
                RetrospectiveMapper.toCompleteCommand(projectId, sprintId));
        return RetrospectiveMapper.toStatusResponse(result);
    }

    @GetMapping("/retrospective/action-items")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ActionItemGroupListResponse listActionItems(
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "ALL")
            @Pattern(regexp = "^(ALL|OPEN|DONE)$", message = "Status must be ALL, OPEN, or DONE")
            String status) {
        var result = listActionItemsQueryHandler.handle(
                RetrospectiveMapper.toListActionItemsQuery(projectId, status));
        return RetrospectiveMapper.toActionItemGroupListResponse(result);
    }

    @PatchMapping("/retrospective/action-items/{actionItemId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ActionItemResponse updateActionItemStatus(
            @PathVariable UUID projectId,
            @PathVariable UUID actionItemId,
            @Valid @RequestBody UpdateActionItemStatusRequest request) {
        var result = updateActionItemStatusCommandHandler.handle(
                RetrospectiveMapper.toUpdateActionItemStatusCommand(projectId, actionItemId, request));
        return RetrospectiveMapper.toActionItemResponse(result);
    }
}
