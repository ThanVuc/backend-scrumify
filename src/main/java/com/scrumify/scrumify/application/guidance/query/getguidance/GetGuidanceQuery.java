package com.scrumify.scrumify.application.guidance.query.getguidance;

import java.util.UUID;

import com.scrumify.scrumify.application.guidance.model.GuidanceContext;

public record GetGuidanceQuery(
        UUID projectId,
        GuidanceContext context,
        UUID entityId) {
}
