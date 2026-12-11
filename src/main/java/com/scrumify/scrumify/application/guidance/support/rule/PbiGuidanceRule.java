package com.scrumify.scrumify.application.guidance.support.rule;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.PbiItem;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

@Component
public class PbiGuidanceRule implements GuidanceRule {

    @Override
    public boolean supports(GuidanceContext context) {
        return context == GuidanceContext.ALL || context == GuidanceContext.PBI;
    }

    @Override
    public List<EvaluatedRecommendation> evaluate(GuidanceSnapshot snapshot, UUID entityId) {
        List<EvaluatedRecommendation> items = new ArrayList<>();
        Set<UUID> pbiIdsWithTasks = snapshot.pbiIdsWithActiveTasks();
        boolean pbiDetailQuery = snapshot.context() == GuidanceContext.PBI && entityId != null;

        for (PbiItem pbi : snapshot.pbis()) {
            if (entityId != null && !pbi.id().equals(entityId)) {
                continue;
            }
            if (pbi.status() == PbiStatus.DONE) {
                continue;
            }

            if (pbi.storyPoints() == null) {
                boolean eligible = pbiDetailQuery
                        || (pbi.sprintId() == null
                                && (pbi.status() == PbiStatus.INPROGRESS
                                        || pbi.status() == PbiStatus.INREVIEW));
                if (eligible) {
                    items.add(EvaluatedRecommendation.from(
                            RecommendationCode.PBI_MISSING_STORY_POINTS,
                            pbi.id(),
                            pbi.code(),
                            pbi.title()));
                }
            }

            if (pbi.sprintId() != null
                    && (pbi.sprintStatus() == SprintStatus.PLANNED
                            || pbi.sprintStatus() == SprintStatus.ACTIVE)
                    && !pbiIdsWithTasks.contains(pbi.id())) {
                items.add(EvaluatedRecommendation.from(
                        RecommendationCode.PBI_NO_CHILD_TASKS,
                        pbi.id(),
                        pbi.code(),
                        pbi.title()));
            }
        }

        return items;
    }
}
