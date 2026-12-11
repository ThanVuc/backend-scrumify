package com.scrumify.scrumify.application.guidance.support;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.guidance.model.DetectGuidanceEvaluation;
import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.repository.GuidanceSnapshotRepository;
import com.scrumify.scrumify.application.guidance.support.rule.GuidanceRule;
import com.scrumify.scrumify.domain.exception.GuidanceTargetNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;

@Component
public class DetectGuidanceEvaluator {
    private final GuidanceSnapshotRepository snapshotRepository;
    private final List<GuidanceRule> rules;

    public DetectGuidanceEvaluator(
            GuidanceSnapshotRepository snapshotRepository,
            List<GuidanceRule> rules) {
        this.snapshotRepository = snapshotRepository;
        this.rules = rules;
    }

    public DetectGuidanceEvaluation evaluate(UUID projectId, GuidanceContext context, UUID entityId) {
        GuidanceContext effectiveContext = context != null ? context : GuidanceContext.ALL;
        GuidanceSnapshot snapshot = snapshotRepository.loadSnapshot(projectId, effectiveContext, entityId);

        if (entityId != null && !snapshot.targetValid()) {
            throw notFoundForContext(effectiveContext);
        }

        List<EvaluatedRecommendation> items = new ArrayList<>();
        for (GuidanceRule rule : rules) {
            if (rule.supports(effectiveContext)) {
                items.addAll(rule.evaluate(snapshot, entityId));
            }
        }

        if (entityId != null) {
            items = items.stream()
                    .filter(item -> entityId.equals(item.targetId()))
                    .toList();
        }

        return new DetectGuidanceEvaluation(
                projectId,
                items.isEmpty(),
                items.size(),
                items);
    }

    private static RuntimeException notFoundForContext(GuidanceContext context) {
        return switch (context) {
            case PBI -> new PbiNotFoundException();
            case TASK -> new TaskNotFoundException();
            case SPRINT -> new SprintNotFoundException();
            case ALL -> new GuidanceTargetNotFoundException();
        };
    }
}
