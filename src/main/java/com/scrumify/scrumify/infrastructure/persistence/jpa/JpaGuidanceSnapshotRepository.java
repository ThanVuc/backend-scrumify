package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public interface JpaGuidanceSnapshotRepository extends Repository<Project, UUID> {

    @Query("""
            select p.id as id,
                   p.code as code,
                   p.title as title,
                   p.status as status,
                   p.storyPoints as storyPoints,
                   s.id as sprintId,
                   s.status as sprintStatus
            from Pbi p
            left join p.sprint s
            where p.backlog.project.id = :projectId
              and p.archivedAt is null
            order by p.createdAt asc
            """)
    List<PbiProjection> findActivePbisByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select p.id as id,
                   p.code as code,
                   p.title as title,
                   p.status as status,
                   p.storyPoints as storyPoints,
                   s.id as sprintId,
                   s.status as sprintStatus
            from Pbi p
            left join p.sprint s
            where p.id = :pbiId
              and p.backlog.project.id = :projectId
              and p.archivedAt is null
            """)
    Optional<PbiProjection> findActivePbiByIdAndProjectId(
            @Param("pbiId") UUID pbiId,
            @Param("projectId") UUID projectId);

    @Query("""
            select p.id as id,
                   p.code as code,
                   p.title as title,
                   p.status as status,
                   p.storyPoints as storyPoints,
                   s.id as sprintId,
                   s.status as sprintStatus
            from Pbi p
            left join p.sprint s
            where s.id = :sprintId
              and p.archivedAt is null
            order by p.createdAt asc
            """)
    List<PbiProjection> findActivePbisBySprintId(@Param("sprintId") UUID sprintId);

    @Query("""
            select distinct t.pbi.id
            from Task t
            join t.pbi p
            where p.backlog.project.id = :projectId
              and t.archivedAt is null
              and p.archivedAt is null
            """)
    Set<UUID> findPbiIdsWithActiveTasksByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select count(t) > 0
            from Task t
            where t.pbi.id = :pbiId
              and t.archivedAt is null
            """)
    boolean existsActiveTaskByPbiId(@Param("pbiId") UUID pbiId);

    @Query("""
            select t.id as id,
                   t.code as code,
                   t.title as title,
                   t.status as status,
                   (case when t.assignee is not null then true else false end) as assigned,
                   t.estimatedTimeHour as estimatedTimeHour
            from Task t
            join t.pbi p
            join p.sprint s
            where p.backlog.project.id = :projectId
              and t.archivedAt is null
              and p.archivedAt is null
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            order by t.createdAt asc
            """)
    List<TaskProjection> findActiveTasksInActiveSprintByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select t.id as id,
                   t.code as code,
                   t.title as title,
                   t.status as status,
                   (case when t.assignee is not null then true else false end) as assigned,
                   t.estimatedTimeHour as estimatedTimeHour,
                   p.archivedAt as pbiArchivedAt,
                   s.status as sprintStatus
            from Task t
            join t.pbi p
            left join p.sprint s
            where t.id = :taskId
              and p.backlog.project.id = :projectId
              and t.archivedAt is null
            """)
    Optional<TaskTargetProjection> findActiveTaskByIdAndProjectId(
            @Param("taskId") UUID taskId,
            @Param("projectId") UUID projectId);

    @Query("""
            select count(t) > 0
            from Task t
            join t.pbi p
            where t.id = :taskId
              and p.backlog.project.id = :projectId
              and t.archivedAt is null
            """)
    boolean existsActiveTaskByIdAndProjectId(
            @Param("taskId") UUID taskId,
            @Param("projectId") UUID projectId);

    @Query("""
            select w.task.id as taskId,
                   coalesce(sum(w.timeHours), 0) as totalHours
            from Worklog w
            where w.task.id in :taskIds
            group by w.task.id
            """)
    List<TaskHoursProjection> sumTimeHoursByTaskIdIn(@Param("taskIds") Collection<UUID> taskIds);

    @Query("""
            select s.id as id,
                   s.code as code,
                   s.name as name,
                   s.status as status,
                   s.goal as goal
            from Sprint s
            where s.project.id = :projectId
              and s.status in :statuses
            order by s.createdAt asc
            """)
    List<SprintProjection> findSprintsByProjectIdAndStatusIn(
            @Param("projectId") UUID projectId,
            @Param("statuses") Collection<SprintStatus> statuses);

    @Query("""
            select s.id as id,
                   s.code as code,
                   s.name as name,
                   s.status as status,
                   s.goal as goal
            from Sprint s
            where s.id = :sprintId
              and s.project.id = :projectId
            """)
    Optional<SprintProjection> findSprintByIdAndProjectId(
            @Param("sprintId") UUID sprintId,
            @Param("projectId") UUID projectId);

    @Query("""
            select count(s) > 0
            from Sprint s
            where s.id = :sprintId
              and s.project.id = :projectId
            """)
    boolean existsSprintByIdAndProjectId(
            @Param("sprintId") UUID sprintId,
            @Param("projectId") UUID projectId);

    interface PbiProjection {
        UUID getId();
        String getCode();
        String getTitle();
        PbiStatus getStatus();
        Integer getStoryPoints();
        UUID getSprintId();
        SprintStatus getSprintStatus();
    }

    interface TaskProjection {
        UUID getId();
        String getCode();
        String getTitle();
        TaskStatus getStatus();
        boolean isAssigned();
        BigDecimal getEstimatedTimeHour();
    }

    interface TaskTargetProjection {
        UUID getId();
        String getCode();
        String getTitle();
        TaskStatus getStatus();
        boolean isAssigned();
        BigDecimal getEstimatedTimeHour();
        Instant getPbiArchivedAt();
        SprintStatus getSprintStatus();
    }

    interface TaskHoursProjection {
        UUID getTaskId();
        BigDecimal getTotalHours();
    }

    interface SprintProjection {
        UUID getId();
        String getCode();
        String getName();
        SprintStatus getStatus();
        String getGoal();
    }
}
