package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.pbi.PbiLink;

public interface JpaPbiLinkRepository extends JpaRepository<PbiLink, UUID> {
    @Query("""
            select l from PbiLink l
            join fetch l.sourcePbi s
            join fetch l.targetPbi t
            where (s.id = :pbiId or t.id = :pbiId)
              and s.archivedAt is null
              and t.archivedAt is null
            order by l.createdAt desc
            """)
    List<PbiLink> findByPbiIdOrderByCreatedAtDesc(@Param("pbiId") UUID pbiId);

    @Query("""
            select l from PbiLink l
            join fetch l.targetPbi
            where l.sourcePbi.id = :sourcePbiId
            """)
    List<PbiLink> findBySourcePbiId(@Param("sourcePbiId") UUID sourcePbiId);
}
