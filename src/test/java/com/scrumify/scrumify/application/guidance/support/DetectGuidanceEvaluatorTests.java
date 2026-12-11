package com.scrumify.scrumify.application.guidance.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.guidance.model.DetectGuidanceEvaluation;
import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.application.guidance.repository.GuidanceSnapshotRepository;
import com.scrumify.scrumify.application.guidance.support.rule.GuidanceRule;
import com.scrumify.scrumify.domain.exception.GuidanceTargetNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;

class DetectGuidanceEvaluatorTests {

    @Test
    void evaluate_selectsSupportedRulesAggregatesAndFiltersByEntityId() {
        UUID projectId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        GuidanceSnapshotRepository snapshotRepository = mock(GuidanceSnapshotRepository.class);
        GuidanceSnapshot snapshot = new GuidanceSnapshot(
                projectId, GuidanceContext.PBI, targetId, true,
                List.of(), Set.of(), List.of(), Map.of(), List.of());
        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.PBI, targetId)).thenReturn(snapshot);

        GuidanceRule pbiRule = new GuidanceRule() {
            @Override
            public boolean supports(GuidanceContext context) {
                return context == GuidanceContext.PBI;
            }

            @Override
            public List<EvaluatedRecommendation> evaluate(GuidanceSnapshot s, UUID entityId) {
                return List.of(
                        EvaluatedRecommendation.from(RecommendationCode.PBI_NO_CHILD_TASKS, targetId, "SCRUM-1", "A"),
                        EvaluatedRecommendation.from(RecommendationCode.PBI_NO_CHILD_TASKS, otherId, "SCRUM-2", "B"));
            }
        };

        GuidanceRule sprintRule = new GuidanceRule() {
            @Override
            public boolean supports(GuidanceContext context) {
                return context == GuidanceContext.SPRINT;
            }

            @Override
            public List<EvaluatedRecommendation> evaluate(GuidanceSnapshot s, UUID entityId) {
                throw new AssertionError("Unsupported rule must not be invoked");
            }
        };

        var evaluator = new DetectGuidanceEvaluator(snapshotRepository, List.of(pbiRule, sprintRule));
        DetectGuidanceEvaluation evaluation = evaluator.evaluate(projectId, GuidanceContext.PBI, targetId);

        assertThat(evaluation.healthy()).isFalse();
        assertThat(evaluation.activeWarningsCount()).isEqualTo(1);
        assertThat(evaluation.items())
                .singleElement()
                .extracting(EvaluatedRecommendation::targetId)
                .isEqualTo(targetId);
        verify(snapshotRepository).loadSnapshot(projectId, GuidanceContext.PBI, targetId);
    }

    @Test
    void evaluate_returnsHealthyWhenNoRecommendations() {
        UUID projectId = UUID.randomUUID();
        GuidanceSnapshotRepository snapshotRepository = mock(GuidanceSnapshotRepository.class);
        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.ALL, null))
                .thenReturn(new GuidanceSnapshot(
                        projectId, GuidanceContext.ALL, null, true,
                        List.of(), Set.of(), List.of(), Map.of(), List.of()));

        var evaluator = new DetectGuidanceEvaluator(snapshotRepository, List.of());
        DetectGuidanceEvaluation evaluation = evaluator.evaluate(projectId, null, null);

        assertThat(evaluation.healthy()).isTrue();
        assertThat(evaluation.activeWarningsCount()).isZero();
        assertThat(evaluation.items()).isEmpty();
    }

    @Test
    void evaluate_throwsContextSpecificNotFoundWhenTargetInvalid() {
        UUID projectId = UUID.randomUUID();
        UUID entityId = UUID.randomUUID();
        GuidanceSnapshotRepository snapshotRepository = mock(GuidanceSnapshotRepository.class);
        var evaluator = new DetectGuidanceEvaluator(snapshotRepository, List.of());

        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.PBI, entityId))
                .thenReturn(invalidSnapshot(projectId, GuidanceContext.PBI, entityId));
        assertThatThrownBy(() -> evaluator.evaluate(projectId, GuidanceContext.PBI, entityId))
                .isInstanceOf(PbiNotFoundException.class);

        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.TASK, entityId))
                .thenReturn(invalidSnapshot(projectId, GuidanceContext.TASK, entityId));
        assertThatThrownBy(() -> evaluator.evaluate(projectId, GuidanceContext.TASK, entityId))
                .isInstanceOf(TaskNotFoundException.class);

        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.SPRINT, entityId))
                .thenReturn(invalidSnapshot(projectId, GuidanceContext.SPRINT, entityId));
        assertThatThrownBy(() -> evaluator.evaluate(projectId, GuidanceContext.SPRINT, entityId))
                .isInstanceOf(SprintNotFoundException.class);

        when(snapshotRepository.loadSnapshot(projectId, GuidanceContext.ALL, entityId))
                .thenReturn(invalidSnapshot(projectId, GuidanceContext.ALL, entityId));
        assertThatThrownBy(() -> evaluator.evaluate(projectId, GuidanceContext.ALL, entityId))
                .isInstanceOf(GuidanceTargetNotFoundException.class);
    }

    private static GuidanceSnapshot invalidSnapshot(UUID projectId, GuidanceContext context, UUID entityId) {
        return new GuidanceSnapshot(
                projectId, context, entityId, false,
                List.of(), Set.of(), List.of(), Map.of(), List.of());
    }
}
