package com.scrumify.scrumify.api.dto.request.retrospective;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record SubmitReflectionRequest(
        @NotEmpty(message = "wentWell must not be empty")
        List<@NotBlank(message = "wentWell item must not be blank") String> wentWell,

        @NotEmpty(message = "needsImprovement must not be empty")
        List<@NotBlank(message = "needsImprovement item must not be blank") String> needsImprovement) {
}
