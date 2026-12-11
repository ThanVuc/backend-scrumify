package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;

public interface JpaStarterGuidelinePreferenceRepository extends JpaRepository<StarterGuidelineDismissal, UUID> {
    Optional<StarterGuidelineDismissal> findByProjectIdAndUserId(UUID projectId, UUID userId);
}
