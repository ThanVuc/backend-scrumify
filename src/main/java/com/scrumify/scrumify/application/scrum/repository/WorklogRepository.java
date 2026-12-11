package com.scrumify.scrumify.application.scrum.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.worklog.Worklog;

public interface WorklogRepository {
    Worklog save(Worklog worklog);
    Optional<Worklog> findById(UUID worklogId);
    List<Worklog> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
    List<Worklog> findByAssigneeIdAndLogDate(UUID assigneeId, LocalDate logDate);
    List<Worklog> findByAssigneeIdAndSprintIdAndLogDate(UUID assigneeId, UUID sprintId, LocalDate logDate);
    Map<UUID, BigDecimal> sumTimeHoursByTaskIdIn(Collection<UUID> taskIds);
    void delete(Worklog worklog);
}
