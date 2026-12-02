package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.epic.Epic;

public interface JpaEpicRepository extends JpaRepository<Epic, UUID> {
    Optional<Epic> findByIdAndProjectIdAndArchivedAtIsNull(UUID epicId, UUID projectId);

    @Query("""
            select e from Epic e
            join fetch e.project
            join fetch e.createdBy
            where e.id = :epicId
            """)
    Optional<Epic> findByIdWithProjectAndCreator(@Param("epicId") UUID epicId);

    @Query("""
            select e from Epic e
            join fetch e.project
            join fetch e.createdBy
            where e.id = :epicId and e.archivedAt is null
            """)
    Optional<Epic> findActiveByIdWithProjectAndCreator(@Param("epicId") UUID epicId);

    @Query("""
            select e from Epic e
            join fetch e.createdBy
            where e.project.id = :projectId
              and e.archivedAt is null
              and (:hasSearch = false
                   or lower(e.name) like :searchPattern
                   or lower(e.code) like :searchPattern)
            order by e.createdAt desc
            """)
    List<Epic> findActiveByProjectIdWithCreator(
            @Param("projectId") UUID projectId,
            @Param("hasSearch") boolean hasSearch,
            @Param("searchPattern") String searchPattern);
}
