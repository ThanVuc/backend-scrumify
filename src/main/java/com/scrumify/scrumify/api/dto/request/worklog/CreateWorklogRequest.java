package com.scrumify.scrumify.api.dto.request.worklog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record CreateWorklogRequest(
        @NotNull(message = "Assignee ID is required")
        UUID assigneeId,

        @NotNull(message = "Time hours is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Time hours must be greater than 0")
        @Digits(integer = 8, fraction = 2, message = "Time hours must have at most 8 integer digits and 2 fractional digits")
        BigDecimal timeHours,

        @NotNull(message = "Log date is required")
        LocalDate logDate,

        String description) {
}
