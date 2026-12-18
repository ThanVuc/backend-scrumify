package com.scrumify.scrumify.application.statistic.query.getmystatistic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.statistic.model.CompletedSprintSummaryRow;
import com.scrumify.scrumify.application.statistic.model.PersonalTaskStatRow;
import com.scrumify.scrumify.application.statistic.model.StatisticRange;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult.AccuracyTrendPoint;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult.CompletionSummary;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult.EstimationBreakdown;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult.Kpis;
import com.scrumify.scrumify.application.statistic.query.getmystatistic.GetMyStatisticResult.PersonalSprintHours;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.application.statistic.support.StatisticSupport;

@Service
@Transactional(readOnly = true)
public class GetMyStatisticQueryHandler {
    private static final BigDecimal ACCURACY_TOLERANCE = new BigDecimal("0.25");

    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final StatisticRepository statisticRepository;

    public GetMyStatisticQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            StatisticRepository statisticRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.statisticRepository = statisticRepository;
    }

    public GetMyStatisticResult handle(GetMyStatisticQuery query) {
        UUID userId = StatisticSupport.requireProjectMember(
                currentUserService, projectRepository, memberRepository, query.projectId());

        StatisticRange range = query.range() != null ? query.range() : StatisticRange.ALL;
        List<CompletedSprintSummaryRow> completedDesc =
                statisticRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(query.projectId());

        List<CompletedSprintSummaryRow> selectedSprints = sliceByRange(completedDesc, range);
        if (selectedSprints.isEmpty()) {
            return emptyResult(range);
        }

        List<UUID> sprintIds = selectedSprints.stream().map(CompletedSprintSummaryRow::id).toList();
        List<PersonalTaskStatRow> allTasks =
                statisticRepository.findCompletedPersonalTasksInSprints(userId, sprintIds);
        Map<UUID, List<PersonalTaskStatRow>> tasksBySprint = allTasks.stream()
                .collect(Collectors.groupingBy(PersonalTaskStatRow::sprintId));

        int totalCompletedTasksCount = allTasks.size();
        BigDecimal totalLoggedHours = BigDecimal.ZERO;
        int evaluatedCount = 0;
        int accurateCount = 0;
        int underestimatedCount = 0;
        int overestimatedCount = 0;
        BigDecimal totalBiasSum = BigDecimal.ZERO;
        int finishedWithinSprintCount = 0;

        List<AccuracyTrendPoint> accuracyTrend = new ArrayList<>(selectedSprints.size());
        List<PersonalSprintHours> sprintHours = new ArrayList<>(selectedSprints.size());

        String mostAccurateSprintName = null;
        BigDecimal mostAccurateSprintPct = StatisticSupport.scale1(BigDecimal.ZERO);

        for (CompletedSprintSummaryRow sprint : selectedSprints) {
            List<PersonalTaskStatRow> sprintTasks = tasksBySprint.getOrDefault(sprint.id(), List.of());
            BigDecimal sprintEstimated = BigDecimal.ZERO;
            BigDecimal sprintActual = BigDecimal.ZERO;
            int sprintEvaluated = 0;
            int sprintAccurate = 0;
            BigDecimal sprintBiasSum = BigDecimal.ZERO;

            for (PersonalTaskStatRow task : sprintTasks) {
                BigDecimal actual = task.actualLoggedHours() == null ? BigDecimal.ZERO : task.actualLoggedHours();
                BigDecimal estimated = task.estimatedTimeHour() == null ? BigDecimal.ZERO : task.estimatedTimeHour();

                totalLoggedHours = totalLoggedHours.add(actual);
                sprintEstimated = sprintEstimated.add(estimated);
                sprintActual = sprintActual.add(actual);

                if (isFinishedWithinSprint(task)) {
                    finishedWithinSprintCount++;
                }

                if (estimated.compareTo(BigDecimal.ZERO) > 0 && actual.compareTo(BigDecimal.ZERO) > 0) {
                    evaluatedCount++;
                    sprintEvaluated++;

                    BigDecimal diff = actual.subtract(estimated);
                    totalBiasSum = totalBiasSum.add(diff);
                    sprintBiasSum = sprintBiasSum.add(diff);

                    BigDecimal threshold = estimated.multiply(ACCURACY_TOLERANCE);
                    if (diff.abs().compareTo(threshold) <= 0) {
                        accurateCount++;
                        sprintAccurate++;
                    } else if (diff.compareTo(threshold) > 0) {
                        underestimatedCount++;
                    } else {
                        overestimatedCount++;
                    }
                }
            }

            BigDecimal sprintAccuracyPct = StatisticSupport.percentage(sprintAccurate, sprintEvaluated);
            BigDecimal sprintBiasHours = sprintEvaluated == 0
                    ? StatisticSupport.scale1(BigDecimal.ZERO)
                    : sprintBiasSum.divide(BigDecimal.valueOf(sprintEvaluated), 1, RoundingMode.HALF_UP);

            accuracyTrend.add(new AccuracyTrendPoint(
                    sprint.id(), sprint.name(), sprintAccuracyPct, sprintBiasHours));
            sprintHours.add(new PersonalSprintHours(
                    sprint.id(),
                    sprint.name(),
                    StatisticSupport.scale2(sprintEstimated),
                    StatisticSupport.scale2(sprintActual)));

            if (sprintEvaluated > 0
                    && (mostAccurateSprintName == null || sprintAccuracyPct.compareTo(mostAccurateSprintPct) >= 0)) {
                mostAccurateSprintName = sprint.name();
                mostAccurateSprintPct = sprintAccuracyPct;
            }
        }

        BigDecimal estimateAccuracyPct = StatisticSupport.percentage(accurateCount, evaluatedCount);
        BigDecimal estimationBiasHours = evaluatedCount == 0
                ? StatisticSupport.scale1(BigDecimal.ZERO)
                : totalBiasSum.divide(BigDecimal.valueOf(evaluatedCount), 1, RoundingMode.HALF_UP);

        Kpis kpis = new Kpis(
                totalCompletedTasksCount,
                StatisticSupport.scale2(totalLoggedHours),
                estimateAccuracyPct,
                estimationBiasHours);

        EstimationBreakdown breakdown = new EstimationBreakdown(
                evaluatedCount,
                accurateCount,
                StatisticSupport.percentage(accurateCount, evaluatedCount),
                underestimatedCount,
                StatisticSupport.percentage(underestimatedCount, evaluatedCount),
                overestimatedCount,
                StatisticSupport.percentage(overestimatedCount, evaluatedCount));

        BigDecimal averageHoursPerTask = totalCompletedTasksCount == 0
                ? StatisticSupport.scale1(BigDecimal.ZERO)
                : totalLoggedHours.divide(BigDecimal.valueOf(totalCompletedTasksCount), 1, RoundingMode.HALF_UP);

        CompletionSummary completionSummary = new CompletionSummary(
                averageHoursPerTask,
                finishedWithinSprintCount,
                totalCompletedTasksCount,
                StatisticSupport.percentage(finishedWithinSprintCount, totalCompletedTasksCount),
                mostAccurateSprintName,
                mostAccurateSprintPct);

        return new GetMyStatisticResult(
                range,
                selectedSprints.size(),
                kpis,
                accuracyTrend,
                breakdown,
                sprintHours,
                completionSummary);
    }

    private List<CompletedSprintSummaryRow> sliceByRange(
            List<CompletedSprintSummaryRow> completedDesc, StatisticRange range) {
        if (completedDesc.isEmpty()) {
            return List.of();
        }
        int limit = switch (range) {
            case LAST_3 -> 3;
            case LAST_5 -> 5;
            case ALL -> completedDesc.size();
        };
        List<CompletedSprintSummaryRow> sliced = new ArrayList<>(
                completedDesc.subList(0, Math.min(limit, completedDesc.size())));
        Collections.reverse(sliced);
        return sliced;
    }

    private boolean isFinishedWithinSprint(PersonalTaskStatRow task) {
        if (task.completedAt() == null || task.sprintEndDate() == null) {
            return false;
        }
        LocalDate completedDate = task.completedAt().atOffset(ZoneOffset.UTC).toLocalDate();
        return !completedDate.isAfter(task.sprintEndDate());
    }

    private GetMyStatisticResult emptyResult(StatisticRange range) {
        BigDecimal zero1 = StatisticSupport.scale1(BigDecimal.ZERO);
        BigDecimal zero2 = StatisticSupport.scale2(BigDecimal.ZERO);
        return new GetMyStatisticResult(
                range,
                0,
                new Kpis(0, zero2, zero1, zero1),
                List.of(),
                new EstimationBreakdown(0, 0, zero1, 0, zero1, 0, zero1),
                List.of(),
                new CompletionSummary(zero1, 0, 0, zero1, null, zero1));
    }
}
