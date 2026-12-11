package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.dailycheckin.CompleteDailyCheckinRequest;
import com.scrumify.scrumify.api.dto.response.dailycheckin.DailyCheckinResponse;
import com.scrumify.scrumify.api.dto.response.dailycheckin.DailyCheckinTodayResponse;
import com.scrumify.scrumify.api.mapper.DailyCheckinMapper;
import com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin.CompleteDailyCheckinCommandHandler;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.GetTodayDailyCheckinQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/sprints/{sprintId}/daily-checkins")
public class DailyCheckinController {
    private final GetTodayDailyCheckinQueryHandler getTodayDailyCheckinQueryHandler;
    private final CompleteDailyCheckinCommandHandler completeDailyCheckinCommandHandler;

    public DailyCheckinController(
            GetTodayDailyCheckinQueryHandler getTodayDailyCheckinQueryHandler,
            CompleteDailyCheckinCommandHandler completeDailyCheckinCommandHandler) {
        this.getTodayDailyCheckinQueryHandler = getTodayDailyCheckinQueryHandler;
        this.completeDailyCheckinCommandHandler = completeDailyCheckinCommandHandler;
    }

    @GetMapping("/today")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DailyCheckinTodayResponse getToday(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId) {
        var result = getTodayDailyCheckinQueryHandler.handle(
                DailyCheckinMapper.toTodayQuery(projectId, sprintId));
        return DailyCheckinMapper.toTodayResponse(result);
    }

    @PostMapping("/today/complete")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DailyCheckinResponse complete(
            @PathVariable UUID projectId,
            @PathVariable UUID sprintId,
            @Valid @RequestBody(required = false) CompleteDailyCheckinRequest request) {
        var result = completeDailyCheckinCommandHandler.handle(
                DailyCheckinMapper.toCompleteCommand(projectId, sprintId, request));
        return DailyCheckinMapper.toResponse(result);
    }
}
