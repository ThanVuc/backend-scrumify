package com.scrumify.scrumify.api.dto.request.worklog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Getter;

@Getter
public class UpdateWorklogRequest {

    private UUID assigneeId;
    private boolean assigneeIdPresent;

    @DecimalMin(value = "0.0", inclusive = false, message = "Time hours must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Time hours must have at most 8 integer digits and 2 fractional digits")
    private BigDecimal timeHours;
    private boolean timeHoursPresent;

    private LocalDate logDate;
    private boolean logDatePresent;

    private String description;
    private boolean descriptionPresent;

    @JsonSetter("assigneeId")
    public void setAssigneeId(UUID assigneeId) {
        this.assigneeId = assigneeId;
        this.assigneeIdPresent = true;
    }

    @JsonSetter("timeHours")
    public void setTimeHours(BigDecimal timeHours) {
        this.timeHours = timeHours;
        this.timeHoursPresent = true;
    }

    @JsonSetter("logDate")
    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
        this.logDatePresent = true;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    @AssertTrue(message = "Assignee ID must not be null")
    public boolean isAssigneeIdValid() {
        return !assigneeIdPresent || assigneeId != null;
    }

    @AssertTrue(message = "Time hours must not be null")
    public boolean isTimeHoursValid() {
        return !timeHoursPresent || timeHours != null;
    }

    @AssertTrue(message = "Log date must not be null")
    public boolean isLogDateValid() {
        return !logDatePresent || logDate != null;
    }
}
