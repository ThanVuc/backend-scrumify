package com.scrumify.scrumify.api.dto.request.sprint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateSprintStatusRequest(
        @NotBlank(message = "Action is required")
        @Pattern(regexp = "^(START|COMPLETE)$", message = "Action must be START or COMPLETE")
        String action) {
}
