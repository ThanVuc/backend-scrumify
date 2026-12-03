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

import com.scrumify.scrumify.api.dto.request.sprint.AddPbiToSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.CreateSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.UpdateSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.UpdateSprintStatusRequest;
import com.scrumify.scrumify.api.dto.response.sprint.SprintDetailResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintListResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintPbiResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintStatusResponse;
import com.scrumify.scrumify.api.mapper.SprintMapper;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createsprint.CreateSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatesprint.UpdateSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.UpdateSprintStatusCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailsprint.DetailSprintQuery;
import com.scrumify.scrumify.application.scrum.query.detailsprint.DetailSprintQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listsprint.ListSprintQuery;
import com.scrumify.scrumify.application.scrum.query.listsprint.ListSprintQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/sprints")
public class SprintController {
    private final CreateSprintCommandHandler createSprintCommandHandler;
    private final ListSprintQueryHandler listSprintQueryHandler;
    private final DetailSprintQueryHandler detailSprintQueryHandler;
    private final UpdateSprintCommandHandler updateSprintCommandHandler;
    private final AddPbiToSprintCommandHandler addPbiToSprintCommandHandler;
    private final UpdateSprintStatusCommandHandler updateSprintStatusCommandHandler;

    public SprintController(
            CreateSprintCommandHandler createSprintCommandHandler,
            ListSprintQueryHandler listSprintQueryHandler,
            DetailSprintQueryHandler detailSprintQueryHandler,
            UpdateSprintCommandHandler updateSprintCommandHandler,
            AddPbiToSprintCommandHandler addPbiToSprintCommandHandler,
            UpdateSprintStatusCommandHandler updateSprintStatusCommandHandler) {
        this.createSprintCommandHandler = createSprintCommandHandler;
        this.listSprintQueryHandler = listSprintQueryHandler;
        this.detailSprintQueryHandler = detailSprintQueryHandler;
        this.updateSprintCommandHandler = updateSprintCommandHandler;
        this.addPbiToSprintCommandHandler = addPbiToSprintCommandHandler;
        this.updateSprintStatusCommandHandler = updateSprintStatusCommandHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintResponse create(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateSprintRequest request) {
        var result = createSprintCommandHandler.handle(
                SprintMapper.toCreateSprintCommand(projectId, request));
        return SprintMapper.toSprintResponse(result);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintListResponse list(
            @PathVariable UUID projectId,
            @RequestParam(required = false) UUID pbiId,
            @RequestParam(required = false) UUID epicId,
            @RequestParam(required = false) String search) {
        var result = listSprintQueryHandler.handle(
                new ListSprintQuery(projectId, pbiId, epicId, search));
        return SprintMapper.toSprintListResponse(result);
    }

    @GetMapping("/{sprintId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintDetailResponse detail(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId) {
        var result = detailSprintQueryHandler.handle(new DetailSprintQuery(projectId, sprintId));
        return SprintMapper.toSprintDetailResponse(result);
    }

    @PatchMapping("/{sprintId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintResponse update(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @Valid @RequestBody UpdateSprintRequest request) {
        var result = updateSprintCommandHandler.handle(
                SprintMapper.toUpdateSprintCommand(projectId, sprintId, request));
        return SprintMapper.toSprintResponse(result);
    }

    @PostMapping("/{sprintId}/pbis")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintPbiResponse addPbis(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @Valid @RequestBody AddPbiToSprintRequest request) {
        var result = addPbiToSprintCommandHandler.handle(
                SprintMapper.toAddPbiToSprintCommand(projectId, sprintId, request));
        return SprintMapper.toSprintPbiResponse(result);
    }

    @PatchMapping("/{sprintId}/status")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public SprintStatusResponse updateStatus(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @Valid @RequestBody UpdateSprintStatusRequest request) {
        var result = updateSprintStatusCommandHandler.handle(
                SprintMapper.toUpdateSprintStatusCommand(projectId, sprintId, request));
        return SprintMapper.toSprintStatusResponse(result);
    }
}
