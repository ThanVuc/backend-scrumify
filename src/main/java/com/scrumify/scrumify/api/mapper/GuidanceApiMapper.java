package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.GuidanceQueryRequest;
import com.scrumify.scrumify.api.dto.response.guidance.DetectGuidanceResponse;
import com.scrumify.scrumify.api.dto.response.guidance.GuidanceRecommendationResponse;
import com.scrumify.scrumify.api.dto.response.guidance.GuidanceResponse;
import com.scrumify.scrumify.api.dto.response.guidance.StarterGuidelineDismissResponse;
import com.scrumify.scrumify.api.dto.response.guidance.StarterGuidelineResponse;
import com.scrumify.scrumify.api.dto.response.guidance.StarterStepResponse;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommand;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.StarterGuidelineDismissResult;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQuery;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQueryResult;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;

public final class GuidanceApiMapper {
    private GuidanceApiMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static GetGuidanceQuery toQuery(UUID projectId, GuidanceQueryRequest request) {
        GuidanceContext context = request == null
                ? GuidanceContext.ALL
                : GuidanceContext.from(request.getScope());
        UUID entityId = request == null ? null : request.getEntityId();
        return new GetGuidanceQuery(projectId, context, entityId);
    }

    public static GetGuidanceQuery toStarterOnlyQuery(UUID projectId) {
        return new GetGuidanceQuery(projectId, GuidanceContext.ALL, null);
    }

    public static DismissStarterGuidelineCommand toDismissCommand(UUID projectId) {
        return new DismissStarterGuidelineCommand(projectId);
    }

    public static GuidanceResponse toGuidanceResponse(GetGuidanceQueryResult result) {
        return new GuidanceResponse(
                result.projectId(),
                toStarterGuidelineResponse(result.starter()),
                toDetectGuidanceResponse(result.detect()));
    }

    public static StarterGuidelineResponse toStarterGuidelineResponse(GetGuidanceQueryResult.StarterResult result) {
        var steps = result.steps().stream()
                .map(s -> new StarterStepResponse(
                        s.key(),
                        s.title(),
                        s.description(),
                        s.completed()))
                .toList();
        return new StarterGuidelineResponse(
                result.projectId(),
                result.dismissed(),
                result.dismissedAt(),
                result.completed(),
                result.visible(),
                result.completedStepsCount(),
                result.totalStepsCount(),
                steps);
    }

    public static DetectGuidanceResponse toDetectGuidanceResponse(GetGuidanceQueryResult.DetectResult result) {
        var items = result.items().stream()
                .map(w -> new GuidanceRecommendationResponse(
                        w.ruleCode(),
                        w.severity(),
                        w.targetType(),
                        w.targetId(),
                        w.targetCode(),
                        w.targetTitle(),
                        w.title()))
                .toList();
        return new DetectGuidanceResponse(
                result.projectId(),
                result.healthy(),
                result.activeWarningsCount(),
                items);
    }

    public static StarterGuidelineDismissResponse toDismissResponse(StarterGuidelineDismissResult result) {
        return new StarterGuidelineDismissResponse(
                result.projectId(),
                result.userId(),
                result.dismissed(),
                result.dismissedAt());
    }
}
