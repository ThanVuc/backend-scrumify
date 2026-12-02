package com.scrumify.scrumify.api.dto.request.checklist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChecklistRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 256, message = "Name must not exceed 256 characters")
        String name) {
}
