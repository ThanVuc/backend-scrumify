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
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

class PbiGuidanceRuleTests {

    private final PbiGuidanceRule rule = new PbiGuidanceRule();

    @Test
    void supports_matchesAllAndPbiOnly() {
        assertThat(rule.supports(GuidanceContext.ALL)).isTrue();
        assertThat(rule.supports(GuidanceContext.PBI)).isTrue();
        assertThat(rule.supports(GuidanceContext.TASK)).isFalse();
        assertThat(rule.supports(GuidanceContext.SPRINT)).isFalse();
    }

    @Test
    void evaluate_handlesDeduplicationInAllDetailQueryDoneAndChildTasks() {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();

        PbiItem sprintUnestimated = new PbiItem(
                UUID.randomUUID(), "SCRUM-1", "Sprint PBI", PbiStatus.TODO, null, sprintId, SprintStatus.ACTIVE);
        PbiItem backlogInProgress = new PbiItem(
                UUID.randomUUID(), "SCRUM-2", "Backlog InProgress", PbiStatus.INPROGRESS, null, null, null);
        PbiItem backlogTodo = new PbiItem(
                UUID.randomUUID(), "SCRUM-3", "Backlog Todo", PbiStatus.TODO, null, null, null);
        PbiItem donePbi = new PbiItem(
                UUID.randomUUID(), "SCRUM-4", "Done PBI", PbiStatus.DONE, null, sprintId, SprintStatus.ACTIVE);
        PbiItem healthyPbi = new PbiItem(
                UUID.randomUUID(), "SCRUM-5", "Healthy PBI", PbiStatus.INREVIEW, 3, sprintId, SprintStatus.ACTIVE);

        var snapshotAll = new GuidanceSnapshot(
                projectId, GuidanceContext.ALL, null, true,
                List.of(sprintUnestimated, backlogInProgress, backlogTodo, donePbi, healthyPbi),
                Set.of(healthyPbi.id()), List.of(), Map.of(), List.of());

        List<EvaluatedRecommendation> allResults = rule.evaluate(snapshotAll, null);
        assertThat(allResults).hasSize(2);
        assertThat(allResults).anyMatch(r ->
                r.code() == RecommendationCode.PBI_NO_CHILD_TASKS && r.targetId().equals(sprintUnestimated.id()));
        assertThat(allResults).anyMatch(r ->
                r.code() == RecommendationCode.PBI_MISSING_STORY_POINTS && r.targetId().equals(backlogInProgress.id()));

        // PBI detail query emits PBI_MISSING_STORY_POINTS even for sprint-assigned PBI, and filters by entityId
        var snapshotDetail = new GuidanceSnapshot(
                projectId, GuidanceContext.PBI, sprintUnestimated.id(), true,
                List.of(sprintUnestimated, backlogInProgress),
                Set.of(), List.of(), Map.of(), List.of());
        List<EvaluatedRecommendation> detailResults = rule.evaluate(snapshotDetail, sprintUnestimated.id());
        assertThat(detailResults)
                .extracting(EvaluatedRecommendation::code)
                .containsExactlyInAnyOrder(
                        RecommendationCode.PBI_MISSING_STORY_POINTS,
                        RecommendationCode.PBI_NO_CHILD_TASKS);
        assertThat(detailResults).allMatch(r -> r.targetId().equals(sprintUnestimated.id()));
    }

    @Test
    void evaluate_returnsEmptyWhenNoViolations() {
        var healthy = new PbiItem(
                UUID.randomUUID(), "SCRUM-1", "Healthy", PbiStatus.TODO, 5, UUID.randomUUID(), SprintStatus.PLANNED);
        var snapshot = new GuidanceSnapshot(
                UUID.randomUUID(), GuidanceContext.ALL, null, true,
                List.of(healthy), Set.of(healthy.id()), List.of(), Map.of(), List.of());

        assertThat(rule.evaluate(snapshot, null)).isEmpty();
    }
}
