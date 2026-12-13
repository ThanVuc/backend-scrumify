package com.scrumify.scrumify.api.dto.request.dailynote;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpsertDailyNoteRequest(
        @NotNull(message = "whatWeDid is required")
        String whatWeDid,

        @NotNull(message = "whatsNext is required")
        String whatsNext,

        @NotNull(message = "version is required")
        @Min(value = 0, message = "version must be greater than or equal to 0")
        Long version) {
}
