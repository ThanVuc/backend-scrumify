package com.scrumify.scrumify.api.dto.request.retrospective;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateActionItemStatusRequest(
        @NotBlank(message = "Status is required")
        @Pattern(regexp = "^(OPEN|DONE)$", message = "Status must be OPEN or DONE")
        String status) {
}
