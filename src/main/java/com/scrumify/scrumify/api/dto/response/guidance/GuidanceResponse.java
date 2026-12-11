package com.scrumify.scrumify.api.dto.response.guidance;

import java.util.UUID;

public record GuidanceResponse(
        UUID projectId,
        StarterGuidelineResponse starter,
        DetectGuidanceResponse detect) {
}
