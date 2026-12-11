package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.worklog.Worklog;

public interface JpaWorklogRepository extends JpaRepository<Worklog, UUID> {
    @Query("""
            select w from Worklog w
            join fetch w.assignee
            join fetch w.task t
            join fetch t.pbi p
            join fetch p.backlog b
            join fetch b.project
            where w.id = :worklogId
            """)
    Optional<Worklog> findByIdWithTaskAndProject(@Param("worklogId") UUID worklogId);

    List<Worklog> findByTaskIdOrderByCreatedAtDesc(UUID taskId);

    @Query("""
            select w from Worklog w
            join fetch w.task t
            where w.assignee.id = :assigneeId
              and w.logDate = :logDate
            """)
    List<Worklog> findByAssigneeIdAndLogDate(
            @Param("assigneeId") UUID assigneeId,
            @Param("logDate") LocalDate logDate);

    @Query("""
            select w from Worklog w
            join fetch w.task t
            join t.pbi p
            where w.assignee.id = :assigneeId
              and w.logDate = :logDate
              and t.archivedAt is null
              and p.archivedAt is null
              and p.sprint.id = :sprintId
            """)
    List<Worklog> findByAssigneeIdAndSprintIdAndLogDate(
            @Param("assigneeId") UUID assigneeId,
            @Param("sprintId") UUID sprintId,
            @Param("logDate") LocalDate logDate);

    @Query("""
            select w.task.id, coalesce(sum(w.timeHours), 0)
            from Worklog w
            where w.task.id in :taskIds
            group by w.task.id
            """)
    List<Object[]> sumTimeHoursByTaskIdIn(@Param("taskIds") Collection<UUID> taskIds);
}
