package com.scrumify.scrumify.application.statistic.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.application.statistic.model.ActiveSprintInfo;
import com.scrumify.scrumify.application.statistic.model.CompletedSprintSummaryRow;
import com.scrumify.scrumify.application.statistic.model.DailyWorklogRow;
import com.scrumify.scrumify.application.statistic.model.PersonalTaskStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintPbiStatRow;
import com.scrumify.scrumify.application.statistic.model.SprintTaskStatRow;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public interface StatisticRepository {
    Optional<ActiveSprintInfo> findActiveSprintByProjectId(UUID projectId);

    List<SprintPbiStatRow> findActivePbisBySprintId(UUID sprintId);

    List<SprintTaskStatRow> findActiveTasksBySprintId(UUID sprintId);

    Map<TaskWorkType, BigDecimal> sumLoggedHoursByWorkTypeForSprint(UUID sprintId);

    List<DailyWorklogRow> sumDailyLoggedHoursForSprint(UUID sprintId, LocalDate startDate, LocalDate endDate);

    BigDecimal sumTotalLoggedHoursForSprint(UUID sprintId);

    List<CompletedSprintSummaryRow> findCompletedSprintsByProjectIdOrderByCompletedAtDesc(UUID projectId);

    List<PersonalTaskStatRow> findCompletedPersonalTasksInSprints(UUID userId, Collection<UUID> sprintIds);
}
