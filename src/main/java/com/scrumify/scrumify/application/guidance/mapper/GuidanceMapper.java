package com.scrumify.scrumify.application.guidance.mapper;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.guidance.model.DetectGuidanceEvaluation;
import com.scrumify.scrumify.application.guidance.query.getguidance.GetGuidanceQueryResult;
import com.scrumify.scrumify.application.guidance.support.StarterProgressEvaluator.StarterProgressEvaluation;

@Component
public class GuidanceMapper {

    public GetGuidanceQueryResult toResult(
            StarterProgressEvaluation starter,
            DetectGuidanceEvaluation detect) {
        return new GetGuidanceQueryResult(
                starter.projectId(),
                toStarterResult(starter),
                toDetectResult(detect));
    }

    public GetGuidanceQueryResult.StarterResult toStarterResult(StarterProgressEvaluation evaluation) {
        var steps = evaluation.steps().stream()
                .map(s -> new GetGuidanceQueryResult.StarterStepResult(
                        s.step().name(),
                        s.step().getTitle(),
                        s.step().getDescription(),
                        s.completed()))
                .toList();

        return new GetGuidanceQueryResult.StarterResult(
                evaluation.projectId(),
                evaluation.dismissed(),
                evaluation.dismissedAt(),
                evaluation.completed(),
                evaluation.visible(),
                evaluation.completedStepsCount(),
                evaluation.totalStepsCount(),
                steps);
    }

    public GetGuidanceQueryResult.DetectResult toDetectResult(DetectGuidanceEvaluation evaluation) {
        var items = evaluation.items().stream()
                .map(item -> new GetGuidanceQueryResult.RecommendationResult(
                        item.code().name(),
                        item.severity().name(),
                        item.targetType(),
                        item.targetId(),
                        item.targetCode(),
                        item.targetTitle(),
                        item.title()))
                .toList();

        return new GetGuidanceQueryResult.DetectResult(
                evaluation.projectId(),
                evaluation.healthy(),
                evaluation.activeWarningsCount(),
                items);
    }
}
