package com.scrumify.scrumify.api.dto.request.sprint;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AddPbiToSprintRequest(
        UUID sprintId,
        @NotEmpty(message = "PBIs list must not be empty")
        List<@NotNull(message = "PBI ID must not be null") UUID> pbis) {
}
