package com.scrumify.scrumify.application.retrospective.repository;

import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveSubmission;

public interface RetrospectiveSubmissionRepository {
    RetrospectiveSubmission save(RetrospectiveSubmission submission);

    boolean existsByRetrospectiveIdAndUserId(UUID retrospectiveId, UUID userId);

    long countByRetrospectiveId(UUID retrospectiveId);
}
