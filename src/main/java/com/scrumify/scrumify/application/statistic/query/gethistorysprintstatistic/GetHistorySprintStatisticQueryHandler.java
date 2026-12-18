package com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.statistic.model.CompletedSprintSummaryRow;
import com.scrumify.scrumify.application.statistic.model.SprintCompletionSnapshotData;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult.CompletedSprintOption;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult.SelectedSprintDetail;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult.VelocitySprintPoint;
import com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic.GetHistorySprintStatisticResult.VelocitySummary;
import com.scrumify.scrumify.application.statistic.repository.SprintCompletionSnapshotRepository;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.application.statistic.support.StatisticSupport;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;

@Service
@Transactional(readOnly = true)
public class GetHistorySprintStatisticQueryHandler {
    private static final int VELOCITY_LIMIT = 5;

    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final StatisticRepository statisticRepository;
    private final SprintCompletionSnapshotRepository snapshotRepository;

    public GetHistorySprintStatisticQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            StatisticRepository statisticRepository,
            SprintCompletionSnapshotRepository snapshotRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.statisticRepository = statisticRepository;
        this.snapshotRepository = snapshotRepository;
    }

    public GetHistorySprintStatisticResult handle(GetHistorySprintStatisticQuery query) {
        StatisticSupport.requireProjectMember(
                currentUserService, projectRepository, memberRepository, query.projectId());

        List<CompletedSprintSummaryRow> completedSprints =
                statisticRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(query.projectId());

        CompletedSprintSummaryRow selectedRow = null;
        if (query.sprintId() != null) {
            selectedRow = completedSprints.stream()
                    .filter(s -> s.id().equals(query.sprintId()))
                    .findFirst()
                    .orElseThrow(SprintNotFoundException::new);
        } else if (!completedSprints.isEmpty()) {
            selectedRow = completedSprints.get(0);
        }

        if (completedSprints.isEmpty()) {
            return new GetHistorySprintStatisticResult(
                    new VelocitySummary(StatisticSupport.scale1(BigDecimal.ZERO), List.of()),
                    List.of(),
                    null);
        }

        List<CompletedSprintSummaryRow> recentFive = new ArrayList<>(
                completedSprints.subList(0, Math.min(VELOCITY_LIMIT, completedSprints.size())));
        Collections.reverse(recentFive);

        Set<UUID> neededIds = new LinkedHashSet<>();
        for (CompletedSprintSummaryRow row : recentFive) {
            neededIds.add(row.id());
        }
        neededIds.add(selectedRow.id());

        Map<UUID, SprintCompletionSnapshotData> snapshotsBySprintId = snapshotRepository.findBySprintIdIn(neededIds)
                .stream()
                .collect(Collectors.toMap(SprintCompletionSnapshotData::sprintId, s -> s));

        List<VelocitySprintPoint> velocityPoints = new ArrayList<>(recentFive.size());
        int totalDeliveredVelocity = 0;
        for (CompletedSprintSummaryRow row : recentFive) {
            SprintCompletionSnapshotData snap = snapshotOrEmpty(snapshotsBySprintId, row.id());
            totalDeliveredVelocity += snap.deliveredStoryPoints();
            velocityPoints.add(new VelocitySprintPoint(
                    row.id(),
                    row.name(),
                    row.startDate(),
                    row.endDate(),
                    snap.committedStoryPoints(),
                    snap.deliveredStoryPoints()));
        }

        BigDecimal averageVelocitySp = recentFive.isEmpty()
                ? StatisticSupport.scale1(BigDecimal.ZERO)
                : BigDecimal.valueOf(totalDeliveredVelocity)
                        .divide(BigDecimal.valueOf(recentFive.size()), 1, RoundingMode.HALF_UP);

        List<CompletedSprintOption> options = completedSprints.stream()
                .map(s -> new CompletedSprintOption(
                        s.id(), s.code(), s.name(), s.startDate(), s.endDate(), s.completedAt()))
                .toList();

        SprintCompletionSnapshotData selectedSnap = snapshotOrEmpty(snapshotsBySprintId, selectedRow.id());
        SelectedSprintDetail selectedDetail = new SelectedSprintDetail(
                selectedRow.id(),
                selectedRow.name(),
                selectedRow.startDate(),
                selectedRow.endDate(),
                selectedSnap.committedStoryPoints(),
                selectedSnap.deliveredStoryPoints(),
                StatisticSupport.percentage(selectedSnap.deliveredStoryPoints(), selectedSnap.committedStoryPoints()),
                selectedSnap.committedPbisCount(),
                selectedSnap.completedPbisCount(),
                StatisticSupport.percentage(selectedSnap.completedPbisCount(), selectedSnap.committedPbisCount()),
                selectedSnap.totalTasksCount(),
                selectedSnap.completedTasksCount(),
                StatisticSupport.percentage(selectedSnap.completedTasksCount(), selectedSnap.totalTasksCount()),
                StatisticSupport.scale2(selectedSnap.estimatedHours()),
                StatisticSupport.scale2(selectedSnap.loggedHours()));

        return new GetHistorySprintStatisticResult(
                new VelocitySummary(averageVelocitySp, velocityPoints),
                options,
                selectedDetail);
    }

    private SprintCompletionSnapshotData snapshotOrEmpty(
            Map<UUID, SprintCompletionSnapshotData> snapshotsBySprintId, UUID sprintId) {
        return snapshotsBySprintId.getOrDefault(
                sprintId,
                new SprintCompletionSnapshotData(
                        sprintId, 0, 0, 0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
