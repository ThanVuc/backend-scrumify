package com.scrumify.scrumify.application.guidance.support.rule;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;

public interface GuidanceRule {
    boolean supports(GuidanceContext context);

    List<EvaluatedRecommendation> evaluate(GuidanceSnapshot snapshot, UUID entityId);
}
