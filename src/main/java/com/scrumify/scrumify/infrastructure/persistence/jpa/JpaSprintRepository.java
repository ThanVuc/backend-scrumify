package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;

public interface JpaSprintRepository extends JpaRepository<Sprint, UUID> {
    Optional<Sprint> findFirstByProjectIdAndStatus(UUID projectId, SprintStatus status);
    Optional<Sprint> findByIdAndProjectId(UUID sprintId, UUID projectId);

    @Query("select s from Sprint s join fetch s.project where s.id = :sprintId")
    Optional<Sprint> findByIdWithProject(@Param("sprintId") UUID sprintId);

    @Query("""
            select s from Sprint s
            join fetch s.createdBy
            where s.id = :sprintId and s.project.id = :projectId
            """)
    Optional<Sprint> findByIdAndProjectIdWithCreator(
            @Param("sprintId") UUID sprintId,
            @Param("projectId") UUID projectId);

    @Query("""
            select s from Sprint s
            join fetch s.createdBy
            where s.project.id = :projectId
              and (:pbiId is null
                   or exists (select 1 from Pbi p where p.sprint = s and p.id = :pbiId and p.archivedAt is null)
                   or exists (select 1 from SprintPbi sp where sp.sprint = s and sp.pbi.id = :pbiId and sp.pbi.archivedAt is null))
              and (:epicId is null
                   or exists (select 1 from Pbi p where p.sprint = s and p.epic.id = :epicId and p.archivedAt is null)
                   or exists (select 1 from SprintPbi sp where sp.sprint = s and sp.pbi.epic.id = :epicId and sp.pbi.archivedAt is null))
              and (:hasSearch = false
                   or lower(s.name) like :searchPattern
                   or lower(s.code) like :searchPattern)
            order by s.createdAt desc
            """)
    List<Sprint> findByProjectIdWithFilters(
            @Param("projectId") UUID projectId,
            @Param("pbiId") UUID pbiId,
            @Param("epicId") UUID epicId,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern);

    boolean existsByProjectIdAndStatusIn(UUID projectId, Collection<SprintStatus> statuses);

    List<Sprint> findByProjectIdAndStatusInOrderByCreatedAtAsc(
            UUID projectId, Collection<SprintStatus> statuses);
}
