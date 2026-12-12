package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveSubmission;

public interface JpaRetrospectiveSubmissionRepository extends JpaRepository<RetrospectiveSubmission, UUID> {
    boolean existsByRetrospectiveIdAndUserId(UUID retrospectiveId, UUID userId);

    long countByRetrospectiveId(UUID retrospectiveId);
}
