package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.dailynews.UserProjectVisit;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public interface JpaDailyNewsRepository extends Repository<UserProjectVisit, UUID> {

    @Query("""
            select coalesce(sum(case when t.status in (
                       com.scrumify.scrumify.domain.entity.task.TaskStatus.TODO,
                       com.scrumify.scrumify.domain.entity.task.TaskStatus.INPROGRESS,
                       com.scrumify.scrumify.domain.entity.task.TaskStatus.INREVIEW) then 1 else 0 end), 0) as unfinishedCount,
                   coalesce(sum(case when t.status = com.scrumify.scrumify.domain.entity.task.TaskStatus.INPROGRESS
                       then 1 else 0 end), 0) as inProgressCount,
                   coalesce(sum(case when t.status = com.scrumify.scrumify.domain.entity.task.TaskStatus.DONE
                       then 1 else 0 end), 0) as doneCount,
                   count(t) as totalCount
            from Task t
            join t.pbi p
            join p.backlog b
            join b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where t.assignee.id = :userId
              and t.archivedAt is null
              and p.archivedAt is null
            """)
    TaskOverviewProjection findAssignedTaskCounts(@Param("userId") UUID userId);

    @Query("""
            select count(distinct s.project.id)
            from Sprint s
            join Member m on m.project = s.project and m.user.id = :userId
            where s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    long countActiveProjectsForUser(@Param("userId") UUID userId);

    @Query("""
            select t.id as id,
                   t.code as code,
                   t.title as title,
                   t.status as status,
                   t.priority as priority,
                   t.dueDate as dueDate,
                   p.id as pbiId,
                   pr.id as projectId,
                   pr.name as projectName,
                   pr.codePrefix as projectCode,
                   s.id as sprintId,
                   s.name as sprintName,
                   t.updatedAt as updatedAt
            from Task t
            join t.pbi p
            left join p.sprint s
            join p.backlog b
            join b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where t.assignee.id = :userId
              and t.archivedAt is null
              and p.archivedAt is null
              and t.status in (
                  com.scrumify.scrumify.domain.entity.task.TaskStatus.TODO,
                  com.scrumify.scrumify.domain.entity.task.TaskStatus.INPROGRESS,
                  com.scrumify.scrumify.domain.entity.task.TaskStatus.INREVIEW)
            order by
              case t.status
                when com.scrumify.scrumify.domain.entity.task.TaskStatus.INPROGRESS then 1
                when com.scrumify.scrumify.domain.entity.task.TaskStatus.INREVIEW then 2
                when com.scrumify.scrumify.domain.entity.task.TaskStatus.TODO then 3
                else 4
              end asc,
              case when t.dueDate is null then 1 else 0 end asc,
              t.dueDate asc,
              t.updatedAt desc
            """)
    List<ContinueWorkingTaskProjection> findContinueWorkingTasks(
            @Param("userId") UUID userId,
            Pageable pageable);

    @Query("""
            select pr.id as projectId,
                   pr.name as name,
                   pr.codePrefix as code,
                   v.lastVisitedAt as lastVisitedAt
            from UserProjectVisit v
            join v.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where v.user.id = :userId
            order by v.lastVisitedAt desc
            """)
    List<RecentProjectVisitProjection> findRecentProjectVisits(
            @Param("userId") UUID userId,
            Pageable pageable);

    @Query("""
            select s.project.id as projectId,
                   s.id as sprintId,
                   s.name as sprintName,
                   s.status as sprintStatus
            from Sprint s
            where s.project.id in :projectIds
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    List<ActiveSprintProjection> findActiveSprintsByProjectIdIn(
            @Param("projectIds") Collection<UUID> projectIds);

    @Query("""
            select pr.id as projectId,
                   coalesce(sum(case when t.status = com.scrumify.scrumify.domain.entity.task.TaskStatus.DONE
                       then 1 else 0 end), 0) as doneCount,
                   count(t) as totalCount
            from Task t
            join t.pbi p
            join p.backlog b
            join b.project pr
            where pr.id in :projectIds
              and t.archivedAt is null
              and p.archivedAt is null
            group by pr.id
            """)
    List<ProjectTaskCountsProjection> findProjectTaskCountsByProjectIdIn(
            @Param("projectIds") Collection<UUID> projectIds);

    @Modifying
    @Query(value = """
            INSERT INTO user_project_visits (id, user_id, project_id, last_visited_at, created_at)
            VALUES (:id, :userId, :projectId, :visitedAt, :visitedAt)
            ON CONFLICT (user_id, project_id)
            DO UPDATE SET last_visited_at = EXCLUDED.last_visited_at
            """, nativeQuery = true)
    void upsertVisit(
            @Param("id") UUID id,
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("visitedAt") Instant visitedAt);

    interface TaskOverviewProjection {
        long getUnfinishedCount();
        long getInProgressCount();
        long getDoneCount();
        long getTotalCount();
    }

    interface ContinueWorkingTaskProjection {
        UUID getId();
        String getCode();
        String getTitle();
        TaskStatus getStatus();
        TaskPriority getPriority();
        LocalDate getDueDate();
        UUID getPbiId();
        UUID getProjectId();
        String getProjectName();
        String getProjectCode();
        UUID getSprintId();
        String getSprintName();
        Instant getUpdatedAt();
    }

    interface RecentProjectVisitProjection {
        UUID getProjectId();
        String getName();
        String getCode();
        Instant getLastVisitedAt();
    }

    interface ActiveSprintProjection {
        UUID getProjectId();
        UUID getSprintId();
        String getSprintName();
        SprintStatus getSprintStatus();
    }

    interface ProjectTaskCountsProjection {
        UUID getProjectId();
        long getDoneCount();
        long getTotalCount();
    }
}
