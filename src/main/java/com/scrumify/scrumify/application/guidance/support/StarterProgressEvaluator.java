package com.scrumify.scrumify.application.guidance.support;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.application.guidance.repository.StarterGuidelinePreferenceRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.enums.guidance.StarterStep;

@Component
public class StarterProgressEvaluator {
    private static final int TOTAL_STEPS = 6;

    private final StarterGuidelinePreferenceRepository preferenceRepository;
    private final PbiRepository pbiRepository;
    private final TaskRepository taskRepository;
    private final SprintRepository sprintRepository;
    private final ProjectDailyNoteRepository dailyNoteRepository;
    private final SprintRetrospectiveRepository retrospectiveRepository;

    public StarterProgressEvaluator(
            StarterGuidelinePreferenceRepository preferenceRepository,
            PbiRepository pbiRepository,
            TaskRepository taskRepository,
            SprintRepository sprintRepository,
            ProjectDailyNoteRepository dailyNoteRepository,
            SprintRetrospectiveRepository retrospectiveRepository) {
        this.preferenceRepository = preferenceRepository;
        this.pbiRepository = pbiRepository;
        this.taskRepository = taskRepository;
        this.sprintRepository = sprintRepository;
        this.dailyNoteRepository = dailyNoteRepository;
        this.retrospectiveRepository = retrospectiveRepository;
    }

    public StarterProgressEvaluation evaluate(UUID projectId, UUID userId) {
        StarterGuidelineDismissal dismissal = preferenceRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElse(null);

        boolean hasPbis = pbiRepository.countTotalByProjectId(projectId) > 0;
        boolean hasTasks = taskRepository.existsActiveByProjectId(projectId);
        boolean hasStartedSprint = sprintRepository.existsByProjectIdAndStatusIn(
                projectId, List.of(SprintStatus.ACTIVE, SprintStatus.COMPLETED));
        boolean hasDailyNote = dailyNoteRepository.existsByProjectId(projectId);
        boolean hasCompletedRetrospective = retrospectiveRepository.existsByProjectIdAndStatus(
                projectId, RetrospectiveStatus.COMPLETED);

        List<EvaluatedStep> steps = List.of(
                new EvaluatedStep(StarterStep.CREATE_PROJECT, true),
                new EvaluatedStep(StarterStep.ADD_PBIS, hasPbis),
                new EvaluatedStep(StarterStep.BREAK_INTO_TASKS, hasTasks),
                new EvaluatedStep(StarterStep.START_SPRINT, hasStartedSprint),
                new EvaluatedStep(StarterStep.DAILY_NOTE, hasDailyNote),
                new EvaluatedStep(StarterStep.RETROSPECTIVE, hasCompletedRetrospective));

        int completedStepsCount = (int) steps.stream()
                .filter(EvaluatedStep::completed)
                .count();
        boolean completed = completedStepsCount == TOTAL_STEPS;
        boolean dismissed = dismissal != null;
        Instant dismissedAt = dismissal == null ? null : dismissal.getDismissedAt();
        boolean visible = !dismissed && !completed;

        return new StarterProgressEvaluation(
                projectId,
                dismissed,
                dismissedAt,
                completed,
                visible,
                completedStepsCount,
                TOTAL_STEPS,
                steps);
    }

    public record StarterProgressEvaluation(
            UUID projectId,
            boolean dismissed,
            Instant dismissedAt,
            boolean completed,
            boolean visible,
            int completedStepsCount,
            int totalStepsCount,
            List<EvaluatedStep> steps) {
    }

    public record EvaluatedStep(
            StarterStep step,
            boolean completed) {
    }
}
