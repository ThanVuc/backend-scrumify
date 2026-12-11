package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaWorklogRepository;

@Repository
public class WorklogRepositoryImpl implements WorklogRepository {
    private final JpaWorklogRepository jpaWorklogRepository;

    public WorklogRepositoryImpl(JpaWorklogRepository jpaWorklogRepository) {
        this.jpaWorklogRepository = jpaWorklogRepository;
    }

    @Override
    public Worklog save(Worklog worklog) {
        return jpaWorklogRepository.save(worklog);
    }

    @Override
    public Optional<Worklog> findById(UUID worklogId) {
        return jpaWorklogRepository.findByIdWithTaskAndProject(worklogId);
    }

    @Override
    public List<Worklog> findByTaskIdOrderByCreatedAtDesc(UUID taskId) {
        return jpaWorklogRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
    }

    @Override
    public List<Worklog> findByAssigneeIdAndLogDate(UUID assigneeId, LocalDate logDate) {
        return jpaWorklogRepository.findByAssigneeIdAndLogDate(assigneeId, logDate);
    }

    @Override
    public List<Worklog> findByAssigneeIdAndSprintIdAndLogDate(
            UUID assigneeId, UUID sprintId, LocalDate logDate) {
        return jpaWorklogRepository.findByAssigneeIdAndSprintIdAndLogDate(assigneeId, sprintId, logDate);
    }

    @Override
    public Map<UUID, BigDecimal> sumTimeHoursByTaskIdIn(Collection<UUID> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return Map.of();
        }
        Map<UUID, BigDecimal> result = new HashMap<>();
        for (Object[] row : jpaWorklogRepository.sumTimeHoursByTaskIdIn(taskIds)) {
            result.put((UUID) row[0], (BigDecimal) row[1]);
        }
        return result;
    }

    @Override
    public void delete(Worklog worklog) {
        jpaWorklogRepository.delete(worklog);
    }
}
