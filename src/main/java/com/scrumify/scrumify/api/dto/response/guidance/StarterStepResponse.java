package com.scrumify.scrumify.api.dto.response.guidance;

public record StarterStepResponse(
        String key,
        String title,
        String description,
        boolean completed) {
}
