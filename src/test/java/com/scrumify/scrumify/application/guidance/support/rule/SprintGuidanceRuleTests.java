package com.scrumify.scrumify.application.guidance.support.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.PbiItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.SprintItem;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

class SprintGuidanceRuleTests {

    private final SprintGuidanceRule rule = new SprintGuidanceRule();

    @Test
    void supports_matchesAllAndSprintOnly() {
        assertThat(rule.supports(GuidanceContext.ALL)).isTrue();
        assertThat(rule.supports(GuidanceContext.SPRINT)).isTrue();
        assertThat(rule.supports(GuidanceContext.PBI)).isFalse();
        assertThat(rule.supports(GuidanceContext.TASK)).isFalse();
    }

    @Test
    void evaluate_checksActiveSprintGoalUnestimatedPbisAndEntityFilter() {
        SprintItem activeNoGoal = new SprintItem(
                UUID.randomUUID(), "SPR-1", "Sprint 1", SprintStatus.ACTIVE, "   ");
        SprintItem plannedNoGoalDoneUnestimated = new SprintItem(
                UUID.randomUUID(), "SPR-2", "Sprint 2", SprintStatus.PLANNED, null);

        PbiItem unestimatedTodo = new PbiItem(
                UUID.randomUUID(), "SCRUM-1", "PBI 1", PbiStatus.TODO, null, activeNoGoal.id(), SprintStatus.ACTIVE);
        PbiItem unestimatedDone = new PbiItem(
                UUID.randomUUID(), "SCRUM-2", "PBI 2", PbiStatus.DONE, null,
                plannedNoGoalDoneUnestimated.id(), SprintStatus.PLANNED);

        var snapshot = new GuidanceSnapshot(
                UUID.randomUUID(), GuidanceContext.ALL, null, true,
                List.of(unestimatedTodo, unestimatedDone), Set.of(), List.of(), Map.of(),
                List.of(activeNoGoal, plannedNoGoalDoneUnestimated));

        List<EvaluatedRecommendation> results = rule.evaluate(snapshot, null);
        assertThat(results)
                .extracting(EvaluatedRecommendation::code)
                .containsExactlyInAnyOrder(
                        RecommendationCode.SPRINT_MISSING_GOAL,
                        RecommendationCode.SPRINT_UNESTIMATED_PBIS);

        List<EvaluatedRecommendation> filtered = rule.evaluate(snapshot, plannedNoGoalDoneUnestimated.id());
        assertThat(filtered).isEmpty();
    }
}
