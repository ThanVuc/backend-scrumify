package com.scrumify.scrumify.application.guidance.support.rule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.PbiItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.SprintItem;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

@Component
public class SprintGuidanceRule implements GuidanceRule {

    @Override
    public boolean supports(GuidanceContext context) {
        return context == GuidanceContext.ALL || context == GuidanceContext.SPRINT;
    }

    @Override
    public List<EvaluatedRecommendation> evaluate(GuidanceSnapshot snapshot, UUID entityId) {
        List<EvaluatedRecommendation> items = new ArrayList<>();

        Map<UUID, List<PbiItem>> pbisBySprintId = snapshot.pbis().stream()
                .filter(p -> p.sprintId() != null)
                .collect(Collectors.groupingBy(PbiItem::sprintId));

        for (SprintItem sprint : snapshot.sprints()) {
            if (entityId != null && !sprint.id().equals(entityId)) {
                continue;
            }

            if (sprint.status() == SprintStatus.ACTIVE
                    && (sprint.goal() == null || sprint.goal().isBlank())) {
                items.add(EvaluatedRecommendation.from(
                        RecommendationCode.SPRINT_MISSING_GOAL,
                        sprint.id(),
                        sprint.code(),
                        sprint.name()));
            }

            List<PbiItem> sprintPbis = pbisBySprintId.getOrDefault(sprint.id(), List.of());
            boolean hasUnestimated = sprintPbis.stream()
                    .anyMatch(p -> p.status() != PbiStatus.DONE && p.storyPoints() == null);
            if (hasUnestimated) {
                items.add(EvaluatedRecommendation.from(
                        RecommendationCode.SPRINT_UNESTIMATED_PBIS,
                        sprint.id(),
                        sprint.code(),
                        sprint.name()));
            }
        }

        return items;
    }
}
