package com.scrumify.scrumify.application.guidance.support.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.TaskItem;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

class TaskGuidanceRuleTests {

    private final TaskGuidanceRule rule = new TaskGuidanceRule();

    @Test
    void supports_matchesAllAndTaskOnly() {
        assertThat(rule.supports(GuidanceContext.ALL)).isTrue();
        assertThat(rule.supports(GuidanceContext.TASK)).isTrue();
        assertThat(rule.supports(GuidanceContext.PBI)).isFalse();
        assertThat(rule.supports(GuidanceContext.SPRINT)).isFalse();
    }

    @Test
    void evaluate_checksAssigneeEstimateOverHoursAndEntityFilter() {
        TaskItem unassignedNoEstimate = new TaskItem(
                UUID.randomUUID(), "SCRUM-10", "Task A", TaskStatus.INPROGRESS, false, null);
        TaskItem exactHours = new TaskItem(
                UUID.randomUUID(), "SCRUM-11", "Task B", TaskStatus.INPROGRESS, true, new BigDecimal("4.00"));
        TaskItem overHoursDone = new TaskItem(
                UUID.randomUUID(), "SCRUM-12", "Task C", TaskStatus.DONE, false, new BigDecimal("2.00"));

        var snapshot = new GuidanceSnapshot(
                UUID.randomUUID(),
                GuidanceContext.ALL,
                null,
                true,
                List.of(),
                Set.of(),
                List.of(unassignedNoEstimate, exactHours, overHoursDone),
                Map.of(
                        exactHours.id(), new BigDecimal("4.00"),
                        overHoursDone.id(), new BigDecimal("3.00")),
                List.of());

        List<EvaluatedRecommendation> results = rule.evaluate(snapshot, null);
        assertThat(results).hasSize(3);
        assertThat(results).anyMatch(r ->
                r.code() == RecommendationCode.TASK_MISSING_ASSIGNEE && r.targetId().equals(unassignedNoEstimate.id()));
        assertThat(results).anyMatch(r ->
                r.code() == RecommendationCode.TASK_MISSING_ESTIMATE && r.targetId().equals(unassignedNoEstimate.id()));
        assertThat(results).anyMatch(r ->
                r.code() == RecommendationCode.TASK_HOURS_EXCEED_ESTIMATE && r.targetId().equals(overHoursDone.id()));

        List<EvaluatedRecommendation> filtered = rule.evaluate(snapshot, overHoursDone.id());
        assertThat(filtered)
                .extracting(EvaluatedRecommendation::code)
                .containsExactly(RecommendationCode.TASK_HOURS_EXCEED_ESTIMATE);
    }

    @Test
    void evaluate_returnsEmptyWhenHealthy() {
        var healthy = new TaskItem(
                UUID.randomUUID(), "SCRUM-1", "Healthy", TaskStatus.TODO, true, new BigDecimal("5.00"));
        var snapshot = new GuidanceSnapshot(
                UUID.randomUUID(), GuidanceContext.TASK, null, true,
                List.of(), Set.of(), List.of(healthy), Map.of(healthy.id(), new BigDecimal("2.50")), List.of());

        assertThat(rule.evaluate(snapshot, null)).isEmpty();
    }
}
