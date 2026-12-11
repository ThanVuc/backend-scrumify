package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public interface JpaPbiRepository extends JpaRepository<Pbi, UUID> {
    @Query("""
            select count(p) from Pbi p
            where p.backlog.project.id = :projectId
              and p.archivedAt is null
              and p.sprint is not null
              and p.sprint.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE
            """)
    long countActiveByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select count(p) from Pbi p
            where p.backlog.project.id = :projectId and p.archivedAt is null
            """)
    long countTotalByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select count(p) from Pbi p
            where p.backlog.project.id = :projectId
              and p.archivedAt is null
              and (p.sprint is null
                   or p.sprint.status <> com.scrumify.scrumify.domain.entity.sprint.SprintStatus.ACTIVE)
            """)
    long countBacklogByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select count(distinct p) from Task t
            join t.pbi p
            where p.backlog.project.id = :projectId
              and p.archivedAt is null
              and t.archivedAt is null
              and (t.workType = com.scrumify.scrumify.domain.entity.task.TaskWorkType.BUG_FIX or t.debt = true)
            """)
    long countDebtByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            select p from Pbi p
            left join fetch p.epic
            left join fetch p.sprint
            join fetch p.createdBy
            join fetch p.backlog b
            join fetch b.project
            where p.id = :pbiId
            """)
    Optional<Pbi> findByIdWithBacklogAndProject(@Param("pbiId") UUID pbiId);

    @Query("""
            select p from Pbi p
            left join fetch p.epic
            left join fetch p.sprint
            join fetch p.createdBy
            join fetch p.backlog b
            join fetch b.project
            where p.id = :pbiId and p.archivedAt is null
            """)
    Optional<Pbi> findActiveByIdWithBacklogAndProject(@Param("pbiId") UUID pbiId);

    @Query("""
            select p from Pbi p
            left join fetch p.epic
            left join fetch p.sprint
            join fetch p.createdBy
            where p.backlog.id = :backlogId
              and p.archivedAt is null
              and (:status is null or p.status = :status)
              and (:epicId is null or p.epic.id = :epicId)
              and (:unassignedEpic = false or p.epic is null)
              and (:hasSearch = false
                   or lower(p.title) like :searchPattern
                   or lower(p.code) like :searchPattern)
            order by
              case when p.moveToTopAt is null then 1 else 0 end asc,
              p.moveToTopAt desc,
              case p.priority
                when com.scrumify.scrumify.domain.entity.pbi.PbiPriority.HIGHEST then 4
                when com.scrumify.scrumify.domain.entity.pbi.PbiPriority.HIGH then 3
                when com.scrumify.scrumify.domain.entity.pbi.PbiPriority.MEDIUM then 2
                when com.scrumify.scrumify.domain.entity.pbi.PbiPriority.LOW then 1
                else 0
              end desc,
              p.createdAt desc
            """)
    List<Pbi> findActiveByBacklogIdWithFilters(
            @Param("backlogId") UUID backlogId,
            @Param("status") PbiStatus status,
            @Param("epicId") UUID epicId,
            @Param("unassignedEpic") boolean unassignedEpic,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern,
            Pageable pageable);

    @Query("""
            select count(p) from Pbi p
            where p.backlog.id = :backlogId
              and p.archivedAt is null
              and (:status is null or p.status = :status)
              and (:epicId is null or p.epic.id = :epicId)
              and (:unassignedEpic = false or p.epic is null)
              and (:hasSearch = false
                   or lower(p.title) like :searchPattern
                   or lower(p.code) like :searchPattern)
            """)
    long countActiveByBacklogIdWithFilters(
            @Param("backlogId") UUID backlogId,
            @Param("status") PbiStatus status,
            @Param("epicId") UUID epicId,
            @Param("unassignedEpic") boolean unassignedEpic,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern);

    @Query("""
            select p from Pbi p
            where p.epic.id = :epicId and p.archivedAt is null
            order by p.createdAt desc
            """)
    List<Pbi> findActiveByEpicId(@Param("epicId") UUID epicId);

    @Query("""
            select p from Pbi p
            where p.epic.id in :epicIds and p.archivedAt is null
            """)
    List<Pbi> findActiveByEpicIdIn(@Param("epicIds") Collection<UUID> epicIds);

    @Query("""
            select p from Pbi p
            where p.id in :pbiIds
              and p.backlog.project.id = :projectId
              and p.archivedAt is null
            """)
    List<Pbi> findActiveByIdInAndProjectId(
            @Param("pbiIds") Collection<UUID> pbiIds,
            @Param("projectId") UUID projectId);

    @Query("""
            select p from Pbi p
            left join fetch p.epic
            join fetch p.createdBy
            join fetch p.backlog
            where p.sprint.id = :sprintId and p.archivedAt is null
            order by p.createdAt asc
            """)
    List<Pbi> findActiveBySprintId(@Param("sprintId") UUID sprintId);

    @Query("""
            select p from Pbi p
            where p.sprint.id in :sprintIds and p.archivedAt is null
            """)
    List<Pbi> findActiveBySprintIdIn(@Param("sprintIds") Collection<UUID> sprintIds);

    @Query("""
            select p from Pbi p
            left join fetch p.sprint
            where p.backlog.project.id = :projectId and p.archivedAt is null
            order by p.createdAt asc
            """)
    List<Pbi> findActiveByProjectIdWithSprint(@Param("projectId") UUID projectId);
}
