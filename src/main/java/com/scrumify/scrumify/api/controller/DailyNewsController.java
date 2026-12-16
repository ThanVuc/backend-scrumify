package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.response.dailynews.DailyNewsResponse;
import com.scrumify.scrumify.api.dto.response.dailynews.ProjectVisitResponse;
import com.scrumify.scrumify.api.mapper.DailyNewsMapper;
import com.scrumify.scrumify.application.dailynews.command.recordprojectvisit.RecordProjectVisitCommandHandler;
import com.scrumify.scrumify.application.dailynews.query.getdailynews.GetDailyNewsQueryHandler;

@RestController
@RequestMapping("/api/v1")
public class DailyNewsController {
    private final GetDailyNewsQueryHandler getDailyNewsQueryHandler;
    private final RecordProjectVisitCommandHandler recordProjectVisitCommandHandler;

    public DailyNewsController(
            GetDailyNewsQueryHandler getDailyNewsQueryHandler,
            RecordProjectVisitCommandHandler recordProjectVisitCommandHandler) {
        this.getDailyNewsQueryHandler = getDailyNewsQueryHandler;
        this.recordProjectVisitCommandHandler = recordProjectVisitCommandHandler;
    }

    @GetMapping("/daily-news")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DailyNewsResponse getDailyNews() {
        return DailyNewsMapper.toDailyNewsResponse(getDailyNewsQueryHandler.handle());
    }

    @PostMapping("/projects/{projectId}/visit")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ProjectVisitResponse recordVisit(@PathVariable UUID projectId) {
        var result = recordProjectVisitCommandHandler.handle(DailyNewsMapper.toVisitCommand(projectId));
        return DailyNewsMapper.toVisitResponse(result);
    }
}
