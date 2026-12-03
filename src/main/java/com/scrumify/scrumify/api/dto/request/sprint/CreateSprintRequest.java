package com.scrumify.scrumify.api.dto.request.sprint;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSprintRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 128, message = "Name must not exceed 128 characters")
        String name,
        String goal,
        LocalDate startDate,
        LocalDate endDate) {

    @AssertTrue(message = "End date must be greater than or equal to start date")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
