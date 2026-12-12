package com.scrumify.scrumify.api.dto.request.retrospective;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateActionItemRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 256, message = "Title must be at most 256 characters")
        String title,

        String description,

        @NotNull(message = "Assignee ID is required")
        UUID assigneeId,

        LocalDate dueDate) {
}
