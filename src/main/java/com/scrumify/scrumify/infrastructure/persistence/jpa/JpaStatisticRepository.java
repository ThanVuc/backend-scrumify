package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public interface JpaStatisticRepository extends Repository<Sprint, UUID> {

    @Query("""
            select s.id as id,
                   s.code as code,
                   s.name as name,
                   s.startDate as startDate,
                   s.endDate as endDate
            from Sprint s
            where s.project.id = :projectId
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    Optional<ActiveSprintProjection> findActiveSprintByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select p.id as id,
                   p.status as status,
                   p.storyPoints as storyPoints,
                   p.completedAt as completedAt
            from Pbi p
            where p.sprint.id = :sprintId
              and p.archivedAt is null
            """)
    List<SprintPbiProjection> findActivePbisBySprintId(@Param("sprintId") UUID sprintId);

    @Query("""
            select t.id as id,
                   t.status as status,
                   t.workType as workType,
                   t.estimatedTimeHour as estimatedTimeHour
            from Task t
            join t.pbi p
            where p.sprint.id = :sprintId
              and p.archivedAt is null
              and t.archivedAt is null
            """)
    List<SprintTaskProjection> findActiveTasksBySprintId(@Param("sprintId") UUID sprintId);

    @Query("""
            select t.workType as workType,
                   coalesce(sum(w.timeHours), 0) as loggedHours
            from Worklog w
            join w.task t
            join t.pbi p
            where p.sprint.id = :sprintId
              and p.archivedAt is null
              and t.archivedAt is null
            group by t.workType
            """)
    List<WorkTypeLoggedHoursProjection> sumLoggedHoursByWorkTypeForSprint(@Param("sprintId") UUID sprintId);

    @Query("""
            select w.logDate as logDate,
                   coalesce(sum(w.timeHours), 0) as loggedHours
            from Worklog w
            join w.task t
            join t.pbi p
            where p.sprint.id = :sprintId
              and p.archivedAt is null
              and t.archivedAt is null
              and w.logDate between :startDate and :endDate
            group by w.logDate
            order by w.logDate asc
            """)
    List<DailyWorklogProjection> sumDailyLoggedHoursForSprint(
            @Param("sprintId") UUID sprintId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            select coalesce(sum(w.timeHours), 0)
            from Worklog w
            join w.task t
            join t.pbi p
            where p.sprint.id = :sprintId
              and p.archivedAt is null
              and t.archivedAt is null
            """)
    BigDecimal sumTotalLoggedHoursForSprint(@Param("sprintId") UUID sprintId);

    @Query("""
            select s.id as id,
                   s.code as code,
                   s.name as name,
                   s.startDate as startDate,
                   s.endDate as endDate,
                   s.completedAt as completedAt
            from Sprint s
            where s.project.id = :projectId
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.COMPLETED
            order by s.completedAt desc, s.createdAt desc
            """)
    List<CompletedSprintProjection> findCompletedSprintsByProjectIdOrderByCompletedAtDesc(
            @Param("projectId") UUID projectId);

    @Query("""
            select t.id as taskId,
                   s.id as sprintId,
                   s.name as sprintName,
                   s.endDate as sprintEndDate,
                   t.estimatedTimeHour as estimatedTimeHour,
                   t.completedAt as completedAt,
                   coalesce(sum(w.timeHours), 0) as actualLoggedHours
            from Task t
            join t.pbi p
            join p.sprint s
            left join Worklog w on w.task = t
            where t.assignee.id = :userId
              and s.id in :sprintIds
              and t.status = com.scrumify.scrumify.domain.entity.task.TaskStatus.DONE
              and t.archivedAt is null
              and p.archivedAt is null
            group by t.id, s.id, s.name, s.endDate, t.estimatedTimeHour, t.completedAt
            """)
    List<PersonalTaskStatProjection> findCompletedPersonalTasksInSprints(
            @Param("userId") UUID userId,
            @Param("sprintIds") Collection<UUID> sprintIds);

    interface ActiveSprintProjection {
        UUID getId();
        String getCode();
        String getName();
        LocalDate getStartDate();
        LocalDate getEndDate();
    }

    interface SprintPbiProjection {
        UUID getId();
        PbiStatus getStatus();
        Integer getStoryPoints();
        Instant getCompletedAt();
    }

    interface SprintTaskProjection {
        UUID getId();
        TaskStatus getStatus();
        TaskWorkType getWorkType();
        BigDecimal getEstimatedTimeHour();
    }

    interface WorkTypeLoggedHoursProjection {
        TaskWorkType getWorkType();
        BigDecimal getLoggedHours();
    }

    interface DailyWorklogProjection {
        LocalDate getLogDate();
        BigDecimal getLoggedHours();
    }

    interface CompletedSprintProjection {
        UUID getId();
        String getCode();
        String getName();
        LocalDate getStartDate();
        LocalDate getEndDate();
        Instant getCompletedAt();
    }

    interface PersonalTaskStatProjection {
        UUID getTaskId();
        UUID getSprintId();
        String getSprintName();
        LocalDate getSprintEndDate();
        BigDecimal getEstimatedTimeHour();
        Instant getCompletedAt();
        BigDecimal getActualLoggedHours();
    }
}
