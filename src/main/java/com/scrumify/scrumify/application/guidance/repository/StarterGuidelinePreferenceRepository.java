package com.scrumify.scrumify.application.guidance.repository;

import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;

public interface StarterGuidelinePreferenceRepository {
    StarterGuidelineDismissal save(StarterGuidelineDismissal dismissal);

    Optional<StarterGuidelineDismissal> findByProjectIdAndUserId(UUID projectId, UUID userId);
}
