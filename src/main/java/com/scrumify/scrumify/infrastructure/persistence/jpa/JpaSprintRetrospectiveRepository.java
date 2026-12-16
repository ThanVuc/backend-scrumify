package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;

public interface JpaSprintRetrospectiveRepository extends JpaRepository<SprintRetrospective, UUID> {
    Optional<SprintRetrospective> findBySprintId(UUID sprintId);

    boolean existsByProjectIdAndStatus(UUID projectId, RetrospectiveStatus status);

    @Query("""
            select r from SprintRetrospective r
            join fetch r.sprint s
            where r.project.id = :projectId
              and s.id <> :excludeSprintId
              and s.status = com.scrumify.scrumify.domain.entity.sprint.SprintStatus.COMPLETED
            order by s.completedAt desc, s.createdAt desc
            """)
    List<SprintRetrospective> findCompletedSprintRetrospectivesBeforeSprint(
            @Param("projectId") UUID projectId,
            @Param("excludeSprintId") UUID excludeSprintId,
            Pageable pageable);
}
