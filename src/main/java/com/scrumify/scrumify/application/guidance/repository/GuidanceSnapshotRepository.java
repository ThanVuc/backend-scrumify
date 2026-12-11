package com.scrumify.scrumify.application.guidance.repository;

import java.util.UUID;

import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;

public interface GuidanceSnapshotRepository {
    GuidanceSnapshot loadSnapshot(UUID projectId, GuidanceContext context, UUID entityId);
}
