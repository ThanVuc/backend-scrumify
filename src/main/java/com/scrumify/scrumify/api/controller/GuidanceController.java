package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.GuidanceQueryRequest;
import com.scrumify.scrumify.api.dto.response.guidance.DetectGuidanceResponse;
import com.scrumify.scrumify.api.dto.response.guidance.GuidanceResponse;
import com.scrumify.scrumify.api.dto.response.guidance.StarterGuidelineDismissResponse;
import com.scrumify.scrumify.api.dto.response.guidance.StarterGuidelineResponse;
import com.scrumify.scrumify.api.mapper.GuidanceApiMapper;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommandHandler;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/guidance")
public class GuidanceController {
    private final GetGuidanceQueryHandler getGuidanceQueryHandler;
    private final DismissStarterGuidelineCommandHandler dismissStarterGuidelineCommandHandler;

    public GuidanceController(
            GetGuidanceQueryHandler getGuidanceQueryHandler,
            DismissStarterGuidelineCommandHandler dismissStarterGuidelineCommandHandler) {
        this.getGuidanceQueryHandler = getGuidanceQueryHandler;
        this.dismissStarterGuidelineCommandHandler = dismissStarterGuidelineCommandHandler;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public GuidanceResponse getGuidance(
            @PathVariable UUID projectId,
            @Valid @ModelAttribute GuidanceQueryRequest request) {
        var result = getGuidanceQueryHandler.handle(GuidanceApiMapper.toQuery(projectId, request));
        return GuidanceApiMapper.toGuidanceResponse(result);
    }

    @GetMapping("/starter")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public StarterGuidelineResponse getStarter(@PathVariable UUID projectId) {
        var result = getGuidanceQueryHandler.handle(GuidanceApiMapper.toStarterOnlyQuery(projectId));
        return GuidanceApiMapper.toStarterGuidelineResponse(result.starter());
    }

    @PostMapping("/starter/dismiss")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public StarterGuidelineDismissResponse dismissStarter(@PathVariable UUID projectId) {
        var result = dismissStarterGuidelineCommandHandler.handle(
                GuidanceApiMapper.toDismissCommand(projectId));
        return GuidanceApiMapper.toDismissResponse(result);
    }

    @GetMapping("/warnings")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public DetectGuidanceResponse getWarnings(
            @PathVariable UUID projectId,
            @Valid @ModelAttribute GuidanceQueryRequest request) {
        var result = getGuidanceQueryHandler.handle(GuidanceApiMapper.toQuery(projectId, request));
        return GuidanceApiMapper.toDetectGuidanceResponse(result.detect());
    }
}
