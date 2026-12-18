package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.statistic.model.ActiveSprintInfo;
import com.scrumify.scrumify.application.statistic.model.CompletedSprintSummaryRow;
import com.scrumify.scrumify.application.statistic.model.DailyWorklogRow;
import com.scrumify.scrumify.application.statistic.model.PersonalTaskStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintPbiStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintTaskStatRow;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaStatisticRepository;

@Repository
public class StatisticRepositoryImpl implements StatisticRepository {
    private final JpaStatisticRepository jpaRepository;

    public StatisticRepositoryImpl(JpaStatisticRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ActiveSprintInfo> findActiveSprintByProjectId(UUID projectId) {
        return jpaRepository.findActiveSprintByProjectId(projectId)
                .map(p -> new ActiveSprintInfo(p.getId(), p.getCode(), p.getName(), p.getStartDate(), p.getEndDate()));
    }

    @Override
    public List<SprintPbiStatRow> findActivePbisBySprintId(UUID sprintId) {
        return jpaRepository.findActivePbisBySprintId(sprintId).stream()
                .map(p -> new SprintPbiStatRow(p.getId(), p.getStatus(), p.getStoryPoints(), p.getCompletedAt()))
                .toList();
    }

    @Override
    public List<SprintTaskStatRow> findActiveTasksBySprintId(UUID sprintId) {
        return jpaRepository.findActiveTasksBySprintId(sprintId).stream()
                .map(t -> new SprintTaskStatRow(t.getId(), t.getStatus(), t.getWorkType(), t.getEstimatedTimeHour()))
                .toList();
    }

    @Override
    public Map<TaskWorkType, BigDecimal> sumLoggedHoursByWorkTypeForSprint(UUID sprintId) {
        Map<TaskWorkType, BigDecimal> result = new EnumMap<>(TaskWorkType.class);
        for (var row : jpaRepository.sumLoggedHoursByWorkTypeForSprint(sprintId)) {
            if (row.getWorkType() != null) {
                result.put(row.getWorkType(), row.getLoggedHours());
            }
        }
        return result;
    }

    @Override
    public List<DailyWorklogRow> sumDailyLoggedHoursForSprint(
            UUID sprintId, LocalDate startDate, LocalDate endDate) {
        return jpaRepository.sumDailyLoggedHoursForSprint(sprintId, startDate, endDate).stream()
                .map(r -> new DailyWorklogRow(r.getLogDate(), r.getLoggedHours()))
                .toList();
    }

    @Override
    public BigDecimal sumTotalLoggedHoursForSprint(UUID sprintId) {
        BigDecimal sum = jpaRepository.sumTotalLoggedHoursForSprint(sprintId);
        return sum == null ? BigDecimal.ZERO : sum;
    }

    @Override
    public List<CompletedSprintSummaryRow> findCompletedSprintsByProjectIdOrderByCompletedAtDesc(UUID projectId) {
        return jpaRepository.findCompletedSprintsByProjectIdOrderByCompletedAtDesc(projectId).stream()
                .map(s -> new CompletedSprintSummaryRow(
                        s.getId(), s.getCode(), s.getName(), s.getStartDate(), s.getEndDate(), s.getCompletedAt()))
                .toList();
    }

    @Override
    public List<PersonalTaskStatRow> findCompletedPersonalTasksInSprints(UUID userId, Collection<UUID> sprintIds) {
        if (sprintIds == null || sprintIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findCompletedPersonalTasksInSprints(userId, sprintIds).stream()
                .map(t -> new PersonalTaskStatRow(
                        t.getTaskId(),
                        t.getSprintId(),
                        t.getSprintName(),
                        t.getSprintEndDate(),
                        t.getEstimatedTimeHour(),
                        t.getCompletedAt(),
                        t.getActualLoggedHours()))
                .toList();
    }
}
