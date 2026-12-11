package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public interface JpaTaskRepository extends JpaRepository<Task, UUID> {
    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            join fetch p.backlog b
            join fetch b.project
            left join fetch t.assignee
            join fetch t.createdBy
            where t.id = :taskId
            """)
    Optional<Task> findByIdWithDetails(@Param("taskId") UUID taskId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            join fetch p.backlog b
            join fetch b.project
            left join fetch t.assignee
            join fetch t.createdBy
            where t.id = :taskId and t.archivedAt is null
            """)
    Optional<Task> findActiveByIdWithDetails(@Param("taskId") UUID taskId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            left join fetch t.assignee
            join fetch t.createdBy
            where t.pbi.id = :pbiId and t.archivedAt is null
            order by t.createdAt asc
            """)
    List<Task> findActiveByPbiIdOrderByCreatedAtAsc(@Param("pbiId") UUID pbiId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            join p.backlog b
            join b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            left join fetch t.assignee
            join fetch t.createdBy
            where t.archivedAt is null
              and p.archivedAt is null
              and pr.id = :projectId
              and (:pbiId is null or p.id = :pbiId)
              and (:isDebt is null or t.debt = :isDebt)
              and (:workType is null or t.workType = :workType)
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
              and (:assigneeId is null or t.assignee.id = :assigneeId)
              and (:sprintId is null or p.sprint.id = :sprintId)
              and (:hasSearch = false
                   or lower(t.title) like :searchPattern
                   or lower(t.code) like :searchPattern)
            order by
              case when :sort = 'POSITION_ASC' then t.position end asc,
              case when :sort = 'POSITION_DESC' then t.position end desc,
              case when :sort = 'UPDATED_AT_ASC' then coalesce(t.updatedAt, t.createdAt) end asc,
              case when :sort = 'UPDATED_AT_DESC' then coalesce(t.updatedAt, t.createdAt) end desc,
              t.createdAt asc
            """)
    List<Task> findActiveForUser(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("pbiId") UUID pbiId,
            @Param("isDebt") Boolean isDebt,
            @Param("workType") TaskWorkType workType,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assigneeId") UUID assigneeId,
            @Param("sprintId") UUID sprintId,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern,
            @Param("sort") String sort,
            Pageable pageable);

    @Query("""
            select count(t) from Task t
            join t.pbi p
            join p.backlog b
            join b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where t.archivedAt is null
              and p.archivedAt is null
              and pr.id = :projectId
              and (:pbiId is null or p.id = :pbiId)
              and (:isDebt is null or t.debt = :isDebt)
              and (:workType is null or t.workType = :workType)
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
              and (:assigneeId is null or t.assignee.id = :assigneeId)
              and (:sprintId is null or p.sprint.id = :sprintId)
              and (:hasSearch = false
                   or lower(t.title) like :searchPattern
                   or lower(t.code) like :searchPattern)
            """)
    long countActiveForUser(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("pbiId") UUID pbiId,
            @Param("isDebt") Boolean isDebt,
            @Param("workType") TaskWorkType workType,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assigneeId") UUID assigneeId,
            @Param("sprintId") UUID sprintId,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern);

    @Query("""
            select max(t.position) from Task t
            join t.pbi p
            join p.backlog b
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint.id = :sprintId
              and t.status = :status
            """)
    Optional<Integer> findMaxPositionInColumnWithSprint(
            @Param("projectId") UUID projectId,
            @Param("sprintId") UUID sprintId,
            @Param("status") TaskStatus status);

    @Query("""
            select max(t.position) from Task t
            join t.pbi p
            join p.backlog b
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint is null
              and t.status = :status
            """)
    Optional<Integer> findMaxPositionInColumnWithoutSprint(
            @Param("projectId") UUID projectId,
            @Param("status") TaskStatus status);

    @Query("""
            select max(t.position) from Task t
            join t.pbi p
            join p.backlog b
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint.id = :sprintId
              and t.status = :status
              and t.id <> :excludeTaskId
            """)
    Optional<Integer> findMaxPositionInColumnExcludingTaskWithSprint(
            @Param("projectId") UUID projectId,
            @Param("sprintId") UUID sprintId,
            @Param("status") TaskStatus status,
            @Param("excludeTaskId") UUID excludeTaskId);

    @Query("""
            select max(t.position) from Task t
            join t.pbi p
            join p.backlog b
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint is null
              and t.status = :status
              and t.id <> :excludeTaskId
            """)
    Optional<Integer> findMaxPositionInColumnExcludingTaskWithoutSprint(
            @Param("projectId") UUID projectId,
            @Param("status") TaskStatus status,
            @Param("excludeTaskId") UUID excludeTaskId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            join p.backlog b
            left join fetch t.assignee
            join fetch t.createdBy
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint.id = :sprintId
              and t.status = :status
              and t.id <> :excludeTaskId
            order by t.position asc, t.createdAt asc
            """)
    List<Task> findActiveInColumnExcludingTaskOrderedWithSprint(
            @Param("projectId") UUID projectId,
            @Param("sprintId") UUID sprintId,
            @Param("status") TaskStatus status,
            @Param("excludeTaskId") UUID excludeTaskId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            left join fetch p.sprint
            join p.backlog b
            left join fetch t.assignee
            join fetch t.createdBy
            where t.archivedAt is null
              and p.archivedAt is null
              and b.project.id = :projectId
              and p.sprint is null
              and t.status = :status
              and t.id <> :excludeTaskId
            order by t.position asc, t.createdAt asc
            """)
    List<Task> findActiveInColumnExcludingTaskOrderedWithoutSprint(
            @Param("projectId") UUID projectId,
            @Param("status") TaskStatus status,
            @Param("excludeTaskId") UUID excludeTaskId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            join p.sprint s
            join fetch p.backlog b
            join fetch b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where t.assignee.id = :userId
              and t.archivedAt is null
              and p.archivedAt is null
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    List<Task> findActiveAssignedToUser(@Param("userId") UUID userId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            join p.sprint s
            join fetch p.backlog b
            join fetch b.project pr
            join Member m on m.project = pr and m.user.id = :userId
            where t.assignee.id = :userId
              and t.archivedAt is null
              and p.archivedAt is null
              and s.id = :sprintId
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    List<Task> findActiveAssignedToUserInSprint(
            @Param("userId") UUID userId,
            @Param("sprintId") UUID sprintId);

    @Query("""
            select count(t) > 0 from Task t
            join t.pbi p
            where p.backlog.project.id = :projectId
              and t.archivedAt is null
              and p.archivedAt is null
            """)
    boolean existsActiveByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select distinct t.pbi.id from Task t
            join t.pbi p
            where p.backlog.project.id = :projectId
              and t.archivedAt is null
              and p.archivedAt is null
            """)
    Set<UUID> findPbiIdsWithActiveTasksByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select t from Task t
            join fetch t.pbi p
            join fetch p.sprint s
            left join fetch t.assignee
            where p.backlog.project.id = :projectId
              and t.archivedAt is null
              and p.archivedAt is null
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            order by t.createdAt asc
            """)
    List<Task> findActiveInActiveSprintByProjectId(@Param("projectId") UUID projectId);
}
