package com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.statistic.model.ActiveSprintInfo;
import com.scrumify.scrumify.application.statistic.model.DailyWorklogRow;
import com.scrumify.scrumify.application.statistic.model.SprintPbiStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintTaskStatRow;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.BurndownPoint;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.DailyLoggedHours;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.DailyLoggedHoursPoint;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.Kpis;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.PbiProgress;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.SprintHeader;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.TaskStatusDistribution;
import com.scrumify.scrumify.application.statistic.query.getactivesprintstatistic.GetActiveSprintStatisticResult.WorkTypeHours;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.application.statistic.support.StatisticSupport;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

@Service
@Transactional(readOnly = true)
public class GetActiveSprintStatisticQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final StatisticRepository statisticRepository;
    private final Clock clock;

    @Autowired
    public GetActiveSprintStatisticQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            StatisticRepository statisticRepository) {
        this(currentUserService, projectRepository, memberRepository, statisticRepository, Clock.systemUTC());
    }

    public GetActiveSprintStatisticQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            StatisticRepository statisticRepository,
            Clock clock) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.statisticRepository = statisticRepository;
        this.clock = clock;
    }

    public GetActiveSprintStatisticResult handle(GetActiveSprintStatisticQuery query) {
        StatisticSupport.requireProjectMember(
                currentUserService, projectRepository, memberRepository, query.projectId());

        ActiveSprintInfo sprint = statisticRepository.findActiveSprintByProjectId(query.projectId())
                .orElse(null);
        if (sprint == null) {
            return new GetActiveSprintStatisticResult(
                    false, null, null, List.of(), null, null, List.of(), null);
        }

        List<SprintPbiStatRow> pbis = statisticRepository.findActivePbisBySprintId(sprint.id());
        List<SprintTaskStatRow> tasks = statisticRepository.findActiveTasksBySprintId(sprint.id());
        Map<TaskWorkType, BigDecimal> loggedByWorkType =
                statisticRepository.sumLoggedHoursByWorkTypeForSprint(sprint.id());
        BigDecimal totalLoggedHours = StatisticSupport.scale2(
                statisticRepository.sumTotalLoggedHoursForSprint(sprint.id()));

        LocalDate today = LocalDate.now(clock);
        LocalDate startDate = sprint.startDate();
        LocalDate endDate = sprint.endDate();
        int totalDays = (startDate != null && endDate != null && !endDate.isBefore(startDate))
                ? (int) ChronoUnit.DAYS.between(startDate, endDate) + 1
                : 0;
        int currentDay = computeCurrentDay(startDate, endDate, today, totalDays);

        SprintHeader header = new SprintHeader(
                sprint.id(),
                sprint.code(),
                sprint.name(),
                startDate,
                endDate,
                currentDay,
                totalDays);

        int totalStoryPoints = 0;
        int completedStoryPoints = 0;
        int completedPbis = 0;
        for (SprintPbiStatRow pbi : pbis) {
            int sp = pbi.storyPoints() == null ? 0 : pbi.storyPoints();
            totalStoryPoints += sp;
            if (pbi.status() == PbiStatus.DONE) {
                completedStoryPoints += sp;
                completedPbis++;
            }
        }

        int todoCount = 0;
        int inProgressCount = 0;
        int inReviewCount = 0;
        int doneCount = 0;
        BigDecimal totalEstimatedHours = BigDecimal.ZERO;
        Map<TaskWorkType, BigDecimal> estimatedByWorkType = new EnumMap<>(TaskWorkType.class);
        Set<TaskWorkType> activeWorkTypes = EnumSet.noneOf(TaskWorkType.class);

        for (SprintTaskStatRow task : tasks) {
            if (task.status() == TaskStatus.TODO) {
                todoCount++;
            } else if (task.status() == TaskStatus.INPROGRESS) {
                inProgressCount++;
            } else if (task.status() == TaskStatus.INREVIEW) {
                inReviewCount++;
            } else if (task.status() == TaskStatus.DONE) {
                doneCount++;
            }
            BigDecimal est = task.estimatedTimeHour() == null ? BigDecimal.ZERO : task.estimatedTimeHour();
            totalEstimatedHours = totalEstimatedHours.add(est);
            if (task.workType() != null) {
                activeWorkTypes.add(task.workType());
                estimatedByWorkType.merge(task.workType(), est, BigDecimal::add);
            }
        }

        int totalTasksCount = tasks.size();
        Kpis kpis = new Kpis(
                totalStoryPoints,
                completedStoryPoints,
                StatisticSupport.percentage(completedStoryPoints, totalStoryPoints),
                totalTasksCount,
                doneCount,
                StatisticSupport.percentage(doneCount, totalTasksCount),
                totalLoggedHours,
                StatisticSupport.scale2(totalEstimatedHours));

        List<BurndownPoint> burndown = buildBurndown(startDate, totalDays, today, totalStoryPoints, pbis);

        int totalPbis = pbis.size();
        PbiProgress pbiProgress = new PbiProgress(
                completedPbis,
                totalPbis - completedPbis,
                totalPbis,
                StatisticSupport.percentage(completedPbis, totalPbis));

        TaskStatusDistribution distribution = new TaskStatusDistribution(
                totalTasksCount, todoCount, inProgressCount, inReviewCount, doneCount);

        List<WorkTypeHours> workTypeHours = buildWorkTypeHours(activeWorkTypes, estimatedByWorkType, loggedByWorkType);
        DailyLoggedHours dailyLoggedHours = buildDailyLoggedHours(sprint.id(), startDate, currentDay);

        return new GetActiveSprintStatisticResult(
                true,
                header,
                kpis,
                burndown,
                pbiProgress,
                distribution,
                workTypeHours,
                dailyLoggedHours);
    }

    private int computeCurrentDay(LocalDate startDate, LocalDate endDate, LocalDate today, int totalDays) {
        if (totalDays == 0 || startDate == null || today.isBefore(startDate)) {
            return 0;
        }
        if (endDate != null && today.isAfter(endDate)) {
            return totalDays;
        }
        return (int) ChronoUnit.DAYS.between(startDate, today) + 1;
    }

    private List<BurndownPoint> buildBurndown(
            LocalDate startDate,
            int totalDays,
            LocalDate today,
            int totalStoryPoints,
            List<SprintPbiStatRow> pbis) {
        if (totalDays <= 0 || startDate == null) {
            return List.of();
        }
        List<BurndownPoint> points = new ArrayList<>(totalDays);
        BigDecimal totalSpBd = BigDecimal.valueOf(totalStoryPoints);
        for (int i = 0; i < totalDays; i++) {
            LocalDate date = startDate.plusDays(i);
            BigDecimal ideal = totalDays <= 1
                    ? BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
                    : totalSpBd.multiply(BigDecimal.valueOf(totalDays - 1 - i))
                            .divide(BigDecimal.valueOf(totalDays - 1), 1, RoundingMode.HALF_UP);

            BigDecimal actual = null;
            if (!date.isAfter(today)) {
                int completedUpToDate = 0;
                for (SprintPbiStatRow pbi : pbis) {
                    if (pbi.status() == PbiStatus.DONE && pbi.completedAt() != null) {
                        LocalDate completedDate = pbi.completedAt().atOffset(ZoneOffset.UTC).toLocalDate();
                        if (!completedDate.isAfter(date)) {
                            completedUpToDate += (pbi.storyPoints() == null ? 0 : pbi.storyPoints());
                        }
                    }
                }
                actual = BigDecimal.valueOf(totalStoryPoints - completedUpToDate)
                        .setScale(1, RoundingMode.HALF_UP);
            }
            points.add(new BurndownPoint(i + 1, date, ideal, actual));
        }
        return points;
    }

    private List<WorkTypeHours> buildWorkTypeHours(
            Set<TaskWorkType> activeWorkTypes,
            Map<TaskWorkType, BigDecimal> estimatedByWorkType,
            Map<TaskWorkType, BigDecimal> loggedByWorkType) {
        List<WorkTypeHours> items = new ArrayList<>();
        for (TaskWorkType workType : TaskWorkType.values()) {
            BigDecimal logged = loggedByWorkType.getOrDefault(workType, BigDecimal.ZERO);
            if (activeWorkTypes.contains(workType) || logged.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal estimated = estimatedByWorkType.getOrDefault(workType, BigDecimal.ZERO);
                items.add(new WorkTypeHours(
                        workType,
                        StatisticSupport.scale2(estimated),
                        StatisticSupport.scale2(logged)));
            }
        }
        return items;
    }

    private DailyLoggedHours buildDailyLoggedHours(
            java.util.UUID sprintId, LocalDate startDate, int currentDay) {
        if (startDate == null || currentDay <= 0) {
            return new DailyLoggedHours(StatisticSupport.scale1(BigDecimal.ZERO), List.of());
        }
        LocalDate endQueryDate = startDate.plusDays(currentDay - 1);
        Map<LocalDate, BigDecimal> loggedByDate = statisticRepository
                .sumDailyLoggedHoursForSprint(sprintId, startDate, endQueryDate)
                .stream()
                .collect(Collectors.toMap(
                        DailyWorklogRow::logDate,
                        DailyWorklogRow::loggedHours,
                        BigDecimal::add));

        List<DailyLoggedHoursPoint> days = new ArrayList<>(currentDay);
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < currentDay; i++) {
            LocalDate date = startDate.plusDays(i);
            BigDecimal logged = StatisticSupport.scale2(loggedByDate.getOrDefault(date, BigDecimal.ZERO));
            total = total.add(logged);
            days.add(new DailyLoggedHoursPoint(i + 1, date, logged));
        }
        BigDecimal average = total.divide(BigDecimal.valueOf(currentDay), 1, RoundingMode.HALF_UP);
        return new DailyLoggedHours(average, days);
    }
}
