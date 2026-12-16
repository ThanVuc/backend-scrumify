package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;

public interface JpaProjectDailyNoteRepository extends JpaRepository<ProjectDailyNote, UUID> {
    Optional<ProjectDailyNote> findByProjectIdAndNoteDate(UUID projectId, LocalDate noteDate);

    boolean existsByProjectId(UUID projectId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ProjectDailyNote n
            set n.whatWeDid = :whatWeDid,
                n.whatsNext = :whatsNext,
                n.version = n.version + 1,
                n.updatedAt = :updatedAt
            where n.id = :id
              and n.version = :expectedVersion
            """)
    int updateWithVersion(
            @Param("id") UUID id,
            @Param("expectedVersion") long expectedVersion,
            @Param("whatWeDid") String whatWeDid,
            @Param("whatsNext") String whatsNext,
            @Param("updatedAt") Instant updatedAt);
}
