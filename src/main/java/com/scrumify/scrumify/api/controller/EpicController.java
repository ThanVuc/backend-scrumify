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

import com.scrumify.scrumify.api.dto.request.epic.CreateEpicRequest;
import com.scrumify.scrumify.api.dto.request.epic.UpdateEpicRequest;
import com.scrumify.scrumify.api.dto.response.epic.EpicDetailResponse;
import com.scrumify.scrumify.api.dto.response.epic.EpicListResponse;
import com.scrumify.scrumify.api.dto.response.epic.EpicResponse;
import com.scrumify.scrumify.api.mapper.EpicMapper;
import com.scrumify.scrumify.application.scrum.command.createepic.CreateEpicCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updateepic.UpdateEpicCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailepic.DetailEpicQuery;
import com.scrumify.scrumify.application.scrum.query.detailepic.DetailEpicQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listepic.ListEpicQuery;
import com.scrumify.scrumify.application.scrum.query.listepic.ListEpicQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class EpicController {
    private final CreateEpicCommandHandler createEpicCommandHandler;
    private final ListEpicQueryHandler listEpicQueryHandler;
    private final DetailEpicQueryHandler detailEpicQueryHandler;
    private final UpdateEpicCommandHandler updateEpicCommandHandler;

    public EpicController(
            CreateEpicCommandHandler createEpicCommandHandler,
            ListEpicQueryHandler listEpicQueryHandler,
            DetailEpicQueryHandler detailEpicQueryHandler,
            UpdateEpicCommandHandler updateEpicCommandHandler) {
        this.createEpicCommandHandler = createEpicCommandHandler;
        this.listEpicQueryHandler = listEpicQueryHandler;
        this.detailEpicQueryHandler = detailEpicQueryHandler;
        this.updateEpicCommandHandler = updateEpicCommandHandler;
    }

    @PostMapping("/projects/{projectId}/epics")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public EpicResponse create(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateEpicRequest request) {
        var result = createEpicCommandHandler.handle(
                EpicMapper.toCreateEpicCommand(projectId, request));
        return EpicMapper.toEpicResponse(result);
    }

    @GetMapping("/projects/{projectId}/epics")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public EpicListResponse list(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String search) {
        var result = listEpicQueryHandler.handle(new ListEpicQuery(projectId, search));
        return EpicMapper.toEpicListResponse(result);
    }

    @GetMapping("/epics/{epicId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public EpicDetailResponse detail(@PathVariable UUID epicId) {
        var result = detailEpicQueryHandler.handle(new DetailEpicQuery(epicId));
        return EpicMapper.toEpicDetailResponse(result);
    }

    @PatchMapping("/epics/{epicId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public EpicResponse update(
            @PathVariable UUID epicId,
            @Valid @RequestBody UpdateEpicRequest request) {
        var result = updateEpicCommandHandler.handle(
                EpicMapper.toUpdateEpicCommand(epicId, request));
        return EpicMapper.toEpicResponse(result);
    }
}
