package com.scrumify.scrumify.application.guidance.query.getguidance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommand;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommandHandler;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.DismissStarterGuidelineCommandValidator;
import com.scrumify.scrumify.application.guidance.command.dismissstarterguideline.StarterGuidelineDismissResult;
import com.scrumify.scrumify.application.guidance.mapper.GuidanceMapper;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.PbiItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.SprintItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.TaskItem;
import com.scrumify.scrumify.application.guidance.repository.GuidanceSnapshotRepository;
import com.scrumify.scrumify.application.guidance.repository.StarterGuidelinePreferenceRepository;
import com.scrumify.scrumify.application.guidance.support.DetectGuidanceEvaluator;
import com.scrumify.scrumify.application.guidance.support.StarterProgressEvaluator;
import com.scrumify.scrumify.application.guidance.support.rule.PbiGuidanceRule;
import com.scrumify.scrumify.application.guidance.support.rule.SprintGuidanceRule;
import com.scrumify.scrumify.application.guidance.support.rule.TaskGuidanceRule;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class GuidanceHandlersTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private StarterGuidelinePreferenceRepository preferenceRepository;
    private PbiRepository pbiRepository;
    private TaskRepository taskRepository;
    private SprintRepository sprintRepository;
    private ProjectDailyNoteRepository dailyNoteRepository;
    private SprintRetrospectiveRepository retrospectiveRepository;
    private GuidanceSnapshotRepository guidanceSnapshotRepository;

    private StarterProgressEvaluator starterProgressEvaluator;
    private DetectGuidanceEvaluator detectGuidanceEvaluator;
    private GuidanceMapper guidanceMapper;
    private GetGuidanceQueryHandler getGuidanceQueryHandler;
    private DismissStarterGuidelineCommandValidator dismissValidator;
    private DismissStarterGuidelineCommandHandler dismissHandler;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        preferenceRepository = mock(StarterGuidelinePreferenceRepository.class);
        pbiRepository = mock(PbiRepository.class);
        taskRepository = mock(TaskRepository.class);
        sprintRepository = mock(SprintRepository.class);
        dailyNoteRepository = mock(ProjectDailyNoteRepository.class);
        retrospectiveRepository = mock(SprintRetrospectiveRepository.class);
        guidanceSnapshotRepository = mock(GuidanceSnapshotRepository.class);

        starterProgressEvaluator = new StarterProgressEvaluator(
                preferenceRepository, pbiRepository, taskRepository, sprintRepository,
                dailyNoteRepository, retrospectiveRepository);
        detectGuidanceEvaluator = new DetectGuidanceEvaluator(
                guidanceSnapshotRepository,
                List.of(new SprintGuidanceRule(), new PbiGuidanceRule(), new TaskGuidanceRule()));
        guidanceMapper = new GuidanceMapper();
        getGuidanceQueryHandler = new GetGuidanceQueryHandler(
                currentUserService, projectRepository,
                starterProgressEvaluator, detectGuidanceEvaluator, guidanceMapper);
        dismissValidator = new DismissStarterGuidelineCommandValidator(projectRepository);
        dismissHandler = new DismissStarterGuidelineCommandHandler(
                currentUserService, userRepository, dismissValidator, preferenceRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(preferenceRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(guidanceSnapshotRepository.loadSnapshot(any(), any(), any()))
                .thenReturn(emptySnapshot(project.getId(), GuidanceContext.ALL, null, true));
    }

    @Test
    void starterGuideline_evaluatesStepsVisibilityAndAuthorization() {
        when(preferenceRepository.findByProjectIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.empty());
        when(pbiRepository.countTotalByProjectId(project.getId())).thenReturn(2L);
        when(taskRepository.existsActiveByProjectId(project.getId())).thenReturn(false);
        when(sprintRepository.existsByProjectIdAndStatusIn(
                project.getId(), List.of(SprintStatus.ACTIVE, SprintStatus.COMPLETED)))
                .thenReturn(false);
        when(dailyNoteRepository.existsByProjectId(project.getId())).thenReturn(true);
        when(retrospectiveRepository.existsByProjectIdAndStatus(project.getId(), RetrospectiveStatus.COMPLETED))
                .thenReturn(false);

        GetGuidanceQueryResult partialResult = getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.ALL, null));
        GetGuidanceQueryResult.StarterResult partial = partialResult.starter();
        assertThat(partial.completedStepsCount()).isEqualTo(3);
        assertThat(partial.totalStepsCount()).isEqualTo(6);
        assertThat(partial.completed()).isFalse();
        assertThat(partial.dismissed()).isFalse();
        assertThat(partial.visible()).isTrue();
        assertThat(partial.steps()).hasSize(6);

        // All 6 completed -> visible becomes false
        when(taskRepository.existsActiveByProjectId(project.getId())).thenReturn(true);
        when(sprintRepository.existsByProjectIdAndStatusIn(
                project.getId(), List.of(SprintStatus.ACTIVE, SprintStatus.COMPLETED)))
                .thenReturn(true);
        when(retrospectiveRepository.existsByProjectIdAndStatus(project.getId(), RetrospectiveStatus.COMPLETED))
                .thenReturn(true);
        GetGuidanceQueryResult.StarterResult allDone = getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.ALL, null)).starter();
        assertThat(allDone.completed()).isTrue();
        assertThat(allDone.visible()).isFalse();

        // Missing project -> 404; non-member -> 403
        UUID missingProjectId = UUID.randomUUID();
        when(projectRepository.findById(missingProjectId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(missingProjectId, GuidanceContext.ALL, null)))
                .isInstanceOf(ProjectNotFoundException.class);

        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.ALL, null)))
                .isInstanceOf(ProjectForbiddenException.class);
    }

    @Test
    void dismissStarter_isIdempotentAndValidatesAccess() {
        when(preferenceRepository.findByProjectIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.empty());
        StarterGuidelineDismissResult created = dismissHandler.handle(
                new DismissStarterGuidelineCommand(project.getId()));
        assertThat(created.dismissed()).isTrue();
        verify(preferenceRepository).save(any());

        StarterGuidelineDismissal existing = new StarterGuidelineDismissal();
        existing.setProject(project);
        existing.setUser(user);
        Instant dismissedAt = Instant.parse("2026-12-10T00:00:00Z");
        existing.setDismissedAt(dismissedAt);
        when(preferenceRepository.findByProjectIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(existing));

        StarterGuidelineDismissResult idempotent = dismissHandler.handle(
                new DismissStarterGuidelineCommand(project.getId()));
        assertThat(idempotent.dismissedAt()).isEqualTo(dismissedAt);
        verify(preferenceRepository).save(any());

        assertThatThrownBy(() -> dismissHandler.handle(new DismissStarterGuidelineCommand(null)))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void detectEngine_evaluatesAll7RulesDeduplicatesAndHandlesHealthyAndEntityFilter() {
        UUID sprintId = UUID.randomUUID();
        SprintItem activeSprint = new SprintItem(
                sprintId, "SCRUM-10", "Sprint 1", SprintStatus.ACTIVE, "  ");

        UUID sprintPbiId = UUID.randomUUID();
        PbiItem sprintPbi = new PbiItem(
                sprintPbiId, "SCRUM-11", "Sprint PBI", PbiStatus.TODO, null, sprintId, SprintStatus.ACTIVE);
        UUID backlogPbiId = UUID.randomUUID();
        PbiItem backlogPbi = new PbiItem(
                backlogPbiId, "SCRUM-12", "Backlog PBI", PbiStatus.INPROGRESS, null, null, null);
        UUID estimatedPbiId = UUID.randomUUID();
        PbiItem estimatedSprintPbi = new PbiItem(
                estimatedPbiId, "SCRUM-13", "Estimated PBI", PbiStatus.INPROGRESS, 5, sprintId, SprintStatus.ACTIVE);

        TaskItem badTask = new TaskItem(
                UUID.randomUUID(), "SCRUM-15", "Task 1", TaskStatus.INPROGRESS, false, null);
        TaskItem overHoursTask = new TaskItem(
                UUID.randomUUID(), "SCRUM-16", "Task 2", TaskStatus.INPROGRESS, true, new BigDecimal("4.00"));

        when(guidanceSnapshotRepository.loadSnapshot(project.getId(), GuidanceContext.ALL, null))
                .thenReturn(new GuidanceSnapshot(
                        project.getId(),
                        GuidanceContext.ALL,
                        null,
                        true,
                        List.of(sprintPbi, backlogPbi, estimatedSprintPbi),
                        Set.of(estimatedPbiId),
                        List.of(badTask, overHoursTask),
                        Map.of(overHoursTask.id(), new BigDecimal("6.00")),
                        List.of(activeSprint)));

        GetGuidanceQueryResult.DetectResult allWarnings = getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.ALL, null)).detect();

        assertThat(allWarnings.healthy()).isFalse();
        assertThat(allWarnings.activeWarningsCount()).isEqualTo(7);
        assertThat(allWarnings.items())
                .extracting(GetGuidanceQueryResult.RecommendationResult::ruleCode)
                .containsExactlyInAnyOrder(
                        "SPRINT_MISSING_GOAL",
                        "SPRINT_UNESTIMATED_PBIS",
                        "PBI_NO_CHILD_TASKS",
                        "PBI_MISSING_STORY_POINTS",
                        "TASK_MISSING_ASSIGNEE",
                        "TASK_MISSING_ESTIMATE",
                        "TASK_HOURS_EXCEED_ESTIMATE");
        assertThat(allWarnings.items())
                .noneMatch(w -> w.ruleCode().equals("PBI_MISSING_STORY_POINTS")
                        && w.targetId().equals(sprintPbiId));

        when(guidanceSnapshotRepository.loadSnapshot(project.getId(), GuidanceContext.PBI, sprintPbiId))
                .thenReturn(new GuidanceSnapshot(
                        project.getId(),
                        GuidanceContext.PBI,
                        sprintPbiId,
                        true,
                        List.of(sprintPbi),
                        Set.of(),
                        List.of(),
                        Map.of(),
                        List.of()));

        GetGuidanceQueryResult.DetectResult pbiDetailWarnings = getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.PBI, sprintPbiId)).detect();
        assertThat(pbiDetailWarnings.items())
                .extracting(GetGuidanceQueryResult.RecommendationResult::ruleCode)
                .containsExactlyInAnyOrder("PBI_MISSING_STORY_POINTS", "PBI_NO_CHILD_TASKS");

        UUID missingEntityId = UUID.randomUUID();
        when(guidanceSnapshotRepository.loadSnapshot(project.getId(), GuidanceContext.PBI, missingEntityId))
                .thenReturn(emptySnapshot(project.getId(), GuidanceContext.PBI, missingEntityId, false));
        assertThatThrownBy(() -> getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.PBI, missingEntityId)))
                .isInstanceOf(PbiNotFoundException.class);

        when(guidanceSnapshotRepository.loadSnapshot(project.getId(), GuidanceContext.ALL, null))
                .thenReturn(emptySnapshot(project.getId(), GuidanceContext.ALL, null, true));
        GetGuidanceQueryResult.DetectResult healthy = getGuidanceQueryHandler.handle(
                new GetGuidanceQuery(project.getId(), GuidanceContext.ALL, null)).detect();
        assertThat(healthy.healthy()).isTrue();
        assertThat(healthy.activeWarningsCount()).isZero();
    }

    private static GuidanceSnapshot emptySnapshot(
            UUID projectId, GuidanceContext context, UUID entityId, boolean targetValid) {
        return new GuidanceSnapshot(
                projectId, context, entityId, targetValid,
                List.of(), Set.of(), List.of(), Map.of(), List.of());
    }
}
