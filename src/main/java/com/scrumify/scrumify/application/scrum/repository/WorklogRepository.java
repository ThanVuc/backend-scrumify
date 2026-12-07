package com.scrumify.scrumify.application.scrum.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.worklog.Worklog;

public interface WorklogRepository {
    Worklog save(Worklog worklog);
    Optional<Worklog> findById(UUID worklogId);
    List<Worklog> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
    List<Worklog> findByAssigneeIdAndLogDate(UUID assigneeId, LocalDate logDate);
    void delete(Worklog worklog);
}
