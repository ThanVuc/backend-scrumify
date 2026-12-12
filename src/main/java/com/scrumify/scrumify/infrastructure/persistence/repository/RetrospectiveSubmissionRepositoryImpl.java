package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveSubmission;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaRetrospectiveSubmissionRepository;

@Repository
public class RetrospectiveSubmissionRepositoryImpl implements RetrospectiveSubmissionRepository {
    private final JpaRetrospectiveSubmissionRepository jpaRepository;

    public RetrospectiveSubmissionRepositoryImpl(JpaRetrospectiveSubmissionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RetrospectiveSubmission save(RetrospectiveSubmission submission) {
        return jpaRepository.save(submission);
    }

    @Override
    public boolean existsByRetrospectiveIdAndUserId(UUID retrospectiveId, UUID userId) {
        return jpaRepository.existsByRetrospectiveIdAndUserId(retrospectiveId, userId);
    }

    @Override
    public long countByRetrospectiveId(UUID retrospectiveId) {
        return jpaRepository.countByRetrospectiveId(retrospectiveId);
    }
}
