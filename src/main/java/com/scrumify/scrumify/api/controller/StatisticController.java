package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.response.statistic.ActiveSprintStatisticResponse;
import com.scrumify.scrumify.api.dto.response.statistic.HistorySprintStatisticResponse;
import com.scrumify.scrumify.api.dto.response.statistic.MyStatisticResponse;
import com.scrumify.scrumify.api.mapper.StatisticMapper;
import com.scrumify.scrumify.application.statistic.model.StatisticRange;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticQueryHandler;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/statistics")
public class StatisticController {
    private final GetActiveSprintStatisticQueryHandler getActiveSprintStatisticQueryHandler;
    private final GetHistorySprintStatisticQueryHandler getHistorySprintStatisticQueryHandler;
    private final GetMyStatisticQueryHandler getMyStatisticQueryHandler;

    public StatisticController(
            GetActiveSprintStatisticQueryHandler getActiveSprintStatisticQueryHandler,
            GetHistorySprintStatisticQueryHandler getHistorySprintStatisticQueryHandler,
            GetMyStatisticQueryHandler getMyStatisticQueryHandler) {
        this.getActiveSprintStatisticQueryHandler = getActiveSprintStatisticQueryHandler;
        this.getHistorySprintStatisticQueryHandler = getHistorySprintStatisticQueryHandler;
        this.getMyStatisticQueryHandler = getMyStatisticQueryHandler;
    }

    @GetMapping("/sprint")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public ActiveSprintStatisticResponse getActiveSprintStatistic(@PathVariable UUID projectId) {
        var result = getActiveSprintStatisticQueryHandler.handle(
                StatisticMapper.toActiveSprintQuery(projectId));
        return StatisticMapper.toActiveSprintResponse(result);
    }

    @GetMapping("/history")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public HistorySprintStatisticResponse getHistorySprintStatistic(
            @PathVariable UUID projectId,
            @RequestParam(required = false) UUID sprintId) {
        var result = getHistorySprintStatisticQueryHandler.handle(
                StatisticMapper.toHistoryQuery(projectId, sprintId));
        return StatisticMapper.toHistoryResponse(result);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public MyStatisticResponse getMyStatistic(
            @PathVariable UUID projectId,
            @RequestParam(required = false, defaultValue = "ALL") StatisticRange range) {
        var result = getMyStatisticQueryHandler.handle(
                StatisticMapper.toMyStatisticQuery(projectId, range));
        return StatisticMapper.toMyStatisticResponse(result);
    }
}
