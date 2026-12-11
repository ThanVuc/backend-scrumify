package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.guidance.repository.StarterGuidelinePreferenceRepository;
import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaStarterGuidelinePreferenceRepository;

@Repository
public class StarterGuidelinePreferenceRepositoryImpl implements StarterGuidelinePreferenceRepository {
    private final JpaStarterGuidelinePreferenceRepository jpaRepository;

    public StarterGuidelinePreferenceRepositoryImpl(JpaStarterGuidelinePreferenceRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public StarterGuidelineDismissal save(StarterGuidelineDismissal dismissal) {
        return jpaRepository.save(dismissal);
    }

    @Override
    public Optional<StarterGuidelineDismissal> findByProjectIdAndUserId(UUID projectId, UUID userId) {
        return jpaRepository.findByProjectIdAndUserId(projectId, userId);
    }
}
