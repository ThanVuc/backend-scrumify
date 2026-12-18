package com.scrumify.scrumify.application.statistic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.statistic.model.ActiveSprintInfo;
import com.scrumify.scrumify.application.statistic.model.CompletedSprintSummaryRow;
import com.scrumify.scrumify.application.statistic.model.DailyWorklogRow;
import com.scrumify.scrumify.application.statistic.model.PersonalTaskStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintCompletionSnapshotData;
import com.scrumify.scrumify.application.statistic.model.SprintPbiStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintTaskStatRow;
import com.scrumify.scrumify.application.statistic.model.StatisticRange;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticQuery;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticQueryHandler;
import com.scrumify.scrumify.application.statistic.repository.SprintCompletionSnapshotRepository;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.StatisticForbiddenException;

class StatisticQueryHandlersTests {

    private CurrentUserService currentUserService;
    private ProjectRepository projectRepository;
    private MemberRepository memberRepository;
    private StatisticRepository statisticRepository;
    private SprintCompletionSnapshotRepository snapshotRepository;

    private User user;
    private Project project;
    private UUID projectId;

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-12T10:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        projectRepository = mock(ProjectRepository.class);
        memberRepository = mock(MemberRepository.class);
        statisticRepository = mock(StatisticRepository.class);
        snapshotRepository = mock(SprintCompletionSnapshotRepository.class);

        user = new User("Dev", "dev@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        projectId = project.getId();

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(memberRepository.existsByProjectIdAndUserId(projectId, user.getId())).thenReturn(true);
    }

    @Test
    void activeSprint_returnsEmptyStateWhenNoActiveSprint() {
        when(statisticRepository.findActiveSprintByProjectId(projectId)).thenReturn(Optional.empty());
        var handler = new GetActiveSprintStatisticQueryHandler(
                currentUserService, projectRepository, memberRepository, statisticRepository, FIXED_CLOCK);

        var result = handler.handle(new GetActiveSprintStatisticQuery(projectId));

        assertThat(result.hasActiveSprint()).isFalse();
        assertThat(result.sprint()).isNull();
        assertThat(result.kpis()).isNull();
        assertThat(result.burndown()).isEmpty();
        assertThat(result.pbiProgress()).isNull();
        assertThat(result.taskStatusDistribution()).isNull();
        assertThat(result.estimatedVsActualByWorkType()).isEmpty();
        assertThat(result.dailyLoggedHours()).isNull();
    }

    @Test
    void activeSprint_computesKpisBurndownWorkTypesAndDailyLogs() {
        UUID sprintId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2026, 12, 10);
        LocalDate end = LocalDate.of(2026, 12, 14);
        when(statisticRepository.findActiveSprintByProjectId(projectId))
                .thenReturn(Optional.of(new ActiveSprintInfo(sprintId, "SPR-1", "Sprint 1", start, end)));

        when(statisticRepository.findActivePbisBySprintId(sprintId)).thenReturn(List.of(
                new SprintPbiStatRow(UUID.randomUUID(), PbiStatus.DONE, 8, Instant.parse("2026-12-11T15:00:00Z")),
                new SprintPbiStatRow(UUID.randomUUID(), PbiStatus.INPROGRESS, 12, null)));

        when(statisticRepository.findActiveTasksBySprintId(sprintId)).thenReturn(List.of(
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.DONE, TaskWorkType.DEVELOPMENT, new BigDecimal("10.00")),
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.INPROGRESS, TaskWorkType.DEVELOPMENT, new BigDecimal("6.00")),
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.TODO, TaskWorkType.TESTING, new BigDecimal("4.00")),
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.INREVIEW, TaskWorkType.DESIGN, null)));

        when(statisticRepository.sumLoggedHoursByWorkTypeForSprint(sprintId)).thenReturn(Map.of(
                TaskWorkType.DEVELOPMENT, new BigDecimal("12.50"),
                TaskWorkType.TESTING, new BigDecimal("2.00")));
        when(statisticRepository.sumTotalLoggedHoursForSprint(sprintId)).thenReturn(new BigDecimal("14.50"));
        when(statisticRepository.sumDailyLoggedHoursForSprint(sprintId, start, LocalDate.of(2026, 12, 12)))
                .thenReturn(List.of(
                        new DailyWorklogRow(LocalDate.of(2026, 12, 10), new BigDecimal("5.50")),
                        new DailyWorklogRow(LocalDate.of(2026, 12, 12), new BigDecimal("9.00"))));

        var handler = new GetActiveSprintStatisticQueryHandler(
                currentUserService, projectRepository, memberRepository, statisticRepository, FIXED_CLOCK);
        var result = handler.handle(new GetActiveSprintStatisticQuery(projectId));

        assertThat(result.hasActiveSprint()).isTrue();
        assertThat(result.sprint().currentDay()).isEqualTo(3);
        assertThat(result.sprint().totalDays()).isEqualTo(5);

        assertThat(result.kpis().totalStoryPoints()).isEqualTo(20);
        assertThat(result.kpis().completedStoryPoints()).isEqualTo(8);
        assertThat(result.kpis().completedStoryPointsPercentage()).isEqualByComparingTo("40.0");
        assertThat(result.kpis().totalTasksCount()).isEqualTo(4);
        assertThat(result.kpis().completedTasksCount()).isEqualTo(1);
        assertThat(result.kpis().completedTasksPercentage()).isEqualByComparingTo("25.0");
        assertThat(result.kpis().totalLoggedHours()).isEqualByComparingTo("14.50");
        assertThat(result.kpis().totalEstimatedHours()).isEqualByComparingTo("20.00");

        assertThat(result.burndown()).hasSize(5);
        assertThat(result.burndown().get(0).idealRemainingSp()).isEqualByComparingTo("20.0");
        assertThat(result.burndown().get(0).actualRemainingSp()).isEqualByComparingTo("20.0");
        assertThat(result.burndown().get(1).idealRemainingSp()).isEqualByComparingTo("15.0");
        assertThat(result.burndown().get(1).actualRemainingSp()).isEqualByComparingTo("12.0");
        assertThat(result.burndown().get(2).actualRemainingSp()).isEqualByComparingTo("12.0");
        assertThat(result.burndown().get(3).actualRemainingSp()).isNull();
        assertThat(result.burndown().get(4).idealRemainingSp()).isEqualByComparingTo("0.0");
        assertThat(result.burndown().get(4).actualRemainingSp()).isNull();

        assertThat(result.pbiProgress().completedCount()).isEqualTo(1);
        assertThat(result.pbiProgress().remainingCount()).isEqualTo(1);
        assertThat(result.pbiProgress().completionPercentage()).isEqualByComparingTo("50.0");

        assertThat(result.taskStatusDistribution().todoCount()).isEqualTo(1);
        assertThat(result.taskStatusDistribution().inProgressCount()).isEqualTo(1);
        assertThat(result.taskStatusDistribution().inReviewCount()).isEqualTo(1);
        assertThat(result.taskStatusDistribution().doneCount()).isEqualTo(1);

        assertThat(result.estimatedVsActualByWorkType()).hasSize(3);
        assertThat(result.dailyLoggedHours().averageHoursPerDay()).isEqualByComparingTo("4.8");
        assertThat(result.dailyLoggedHours().days()).hasSize(3);
        assertThat(result.dailyLoggedHours().days().get(1).loggedHours()).isEqualByComparingTo("0.00");
    }

    @Test
    void activeSprint_validatesProjectAndMembership() {
        var handler = new GetActiveSprintStatisticQueryHandler(
                currentUserService, projectRepository, memberRepository, statisticRepository, FIXED_CLOCK);

        when(memberRepository.existsByProjectIdAndUserId(projectId, user.getId())).thenReturn(false);
        assertThatThrownBy(() -> handler.handle(new GetActiveSprintStatisticQuery(projectId)))
                .isInstanceOf(StatisticForbiddenException.class);

        UUID unknownProject = UUID.randomUUID();
        when(projectRepository.findById(unknownProject)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new GetActiveSprintStatisticQuery(unknownProject)))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void historySprint_handlesEmptyAndTopFiveVelocityAndSelectedSprint() {
        var handler = new GetHistorySprintStatisticQueryHandler(
                currentUserService, projectRepository, memberRepository, statisticRepository, snapshotRepository);

        when(statisticRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(projectId))
                .thenReturn(List.of());
        var empty = handler.handle(new GetHistorySprintStatisticQuery(projectId, null));
        assertThat(empty.velocity().averageVelocitySp()).isEqualByComparingTo("0.0");
        assertThat(empty.velocity().sprints()).isEmpty();
        assertThat(empty.completedSprints()).isEmpty();
        assertThat(empty.selectedSprint()).isNull();

        UUID s1 = UUID.randomUUID();
        UUID s2 = UUID.randomUUID();
        UUID s3 = UUID.randomUUID();
        UUID s4 = UUID.randomUUID();
        UUID s5 = UUID.randomUUID();
        UUID s6 = UUID.randomUUID();
        List<CompletedSprintSummaryRow> desc = List.of(
                completedRow(s6, "Sprint 6", "2026-12-08T10:00:00Z"),
                completedRow(s5, "Sprint 5", "2026-12-01T10:00:00Z"),
                completedRow(s4, "Sprint 4", "2026-11-24T10:00:00Z"),
                completedRow(s3, "Sprint 3", "2026-11-17T10:00:00Z"),
                completedRow(s2, "Sprint 2", "2026-11-10T10:00:00Z"),
                completedRow(s1, "Sprint 1", "2026-11-03T10:00:00Z"));
        when(statisticRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(projectId))
                .thenReturn(desc);
        when(snapshotRepository.findBySprintIdIn(any())).thenReturn(List.of(
                new SprintCompletionSnapshotData(s6, 20, 18, 4, 3, 10, 9, new BigDecimal("40.00"), new BigDecimal("38.50")),
                new SprintCompletionSnapshotData(s5, 25, 25, 5, 5, 12, 12, new BigDecimal("50.00"), new BigDecimal("48.00")),
                new SprintCompletionSnapshotData(s4, 30, 20, 6, 4, 15, 10, new BigDecimal("60.00"), new BigDecimal("55.00")),
                new SprintCompletionSnapshotData(s3, 15, 12, 3, 2, 8, 7, new BigDecimal("30.00"), new BigDecimal("28.00"))));

        var res = handler.handle(new GetHistorySprintStatisticQuery(projectId, null));
        assertThat(res.completedSprints()).hasSize(6);
        assertThat(res.velocity().sprints()).hasSize(5);
        assertThat(res.velocity().sprints().get(0).sprintId()).isEqualTo(s2);
        assertThat(res.velocity().sprints().get(4).sprintId()).isEqualTo(s6);
        // (0 + 12 + 20 + 25 + 18) / 5 = 15.0
        assertThat(res.velocity().averageVelocitySp()).isEqualByComparingTo("15.0");
        assertThat(res.selectedSprint().sprintId()).isEqualTo(s6);
        assertThat(res.selectedSprint().deliveryRatePercentage()).isEqualByComparingTo("90.0");

        assertThatThrownBy(() -> handler.handle(new GetHistorySprintStatisticQuery(projectId, UUID.randomUUID())))
                .isInstanceOf(SprintNotFoundException.class);
    }

    @Test
    void myStatistic_classifiesBoundariesAndSlicesByRange() {
        var handler = new GetMyStatisticQueryHandler(
                currentUserService, projectRepository, memberRepository, statisticRepository);

        UUID s1 = UUID.randomUUID();
        UUID s2 = UUID.randomUUID();
        UUID s3 = UUID.randomUUID();
        UUID s4 = UUID.randomUUID();
        when(statisticRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(projectId))
                .thenReturn(List.of(
                        completedRow(s4, "Sprint 4", "2026-12-08T10:00:00Z"),
                        completedRow(s3, "Sprint 3", "2026-12-01T10:00:00Z"),
                        completedRow(s2, "Sprint 2", "2026-11-24T10:00:00Z"),
                        completedRow(s1, "Sprint 1", "2026-11-17T10:00:00Z")));

        LocalDate sprintEnd = LocalDate.of(2026, 12, 8);
        when(statisticRepository.findCompletedPersonalTasksInSprints(eq(user.getId()), any()))
                .thenReturn(List.of(
                        // Exact +25% boundary -> Accurate (est 4.0, actual 5.0, diff +1.0)
                        new PersonalTaskStatRow(UUID.randomUUID(), s2, "Sprint 2", sprintEnd,
                                new BigDecimal("4.00"), Instant.parse("2026-12-08T20:00:00Z"), new BigDecimal("5.00")),
                        // Underestimated (est 4.0, actual 6.0, diff +2.0)
                        new PersonalTaskStatRow(UUID.randomUUID(), s3, "Sprint 3", sprintEnd,
                                new BigDecimal("4.00"), Instant.parse("2026-12-09T01:00:00Z"), new BigDecimal("6.00")),
                        // Overestimated (est 8.0, actual 5.0, diff -3.0)
                        new PersonalTaskStatRow(UUID.randomUUID(), s4, "Sprint 4", sprintEnd,
                                new BigDecimal("8.00"), Instant.parse("2026-12-07T12:00:00Z"), new BigDecimal("5.00")),
                        // Excluded from evaluation (est 0), still counted in completedTasksCount & logged hours
                        new PersonalTaskStatRow(UUID.randomUUID(), s4, "Sprint 4", sprintEnd,
                                BigDecimal.ZERO, Instant.parse("2026-12-07T12:00:00Z"), new BigDecimal("2.00"))));

        var result = handler.handle(new GetMyStatisticQuery(projectId, StatisticRange.LAST_3));

        assertThat(result.range()).isEqualTo(StatisticRange.LAST_3);
        assertThat(result.sprintsCount()).isEqualTo(3);
        assertThat(result.accuracyTrend()).extracting("sprintId").containsExactly(s2, s3, s4);
        assertThat(result.kpis().completedTasksCount()).isEqualTo(4);
        assertThat(result.kpis().totalLoggedHours()).isEqualByComparingTo("18.00");
        assertThat(result.kpis().estimateAccuracyPercentage()).isEqualByComparingTo("33.3");
        // (1.0 + 2.0 - 3.0) / 3 = 0.0
        assertThat(result.kpis().estimationBiasHours()).isEqualByComparingTo("0.0");

        assertThat(result.estimationBreakdown().evaluatedTasksCount()).isEqualTo(3);
        assertThat(result.estimationBreakdown().accurateCount()).isEqualTo(1);
        assertThat(result.estimationBreakdown().underestimatedCount()).isEqualTo(1);
        assertThat(result.estimationBreakdown().overestimatedCount()).isEqualTo(1);

        assertThat(result.completionSummary().finishedWithinSprintCount()).isEqualTo(3);
        assertThat(result.completionSummary().finishedWithinSprintPercentage()).isEqualByComparingTo("75.0");
        assertThat(result.completionSummary().mostAccurateSprintName()).isEqualTo("Sprint 2");
        assertThat(result.completionSummary().mostAccurateSprintPercentage()).isEqualByComparingTo("100.0");
    }

    private CompletedSprintSummaryRow completedRow(UUID id, String name, String completedAt) {
        return new CompletedSprintSummaryRow(
                id,
                "SPR",
                name,
                LocalDate.of(2026, 11, 25),
                LocalDate.of(2026, 12, 8),
                Instant.parse(completedAt));
    }
}
