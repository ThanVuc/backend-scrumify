package com.scrumify.scrumify.api.dto.request.epic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEpicRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 128, message = "Name must not exceed 128 characters")
        String name,

        String description) {
}
