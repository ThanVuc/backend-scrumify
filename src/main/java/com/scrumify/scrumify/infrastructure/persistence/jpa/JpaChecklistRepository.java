package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.checklist.Checklist;

public interface JpaChecklistRepository extends JpaRepository<Checklist, UUID> {
    @Query("""
            select c from Checklist c
            join fetch c.task t
            join fetch t.pbi p
            join fetch p.backlog b
            join fetch b.project
            where c.id = :checklistId
            """)
    Optional<Checklist> findByIdWithTaskAndProject(@Param("checklistId") UUID checklistId);

    List<Checklist> findByTaskIdOrderByCreatedAtAsc(UUID taskId);
}
