package com.scrumify.scrumify.api.dto.request.sprint;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateSprintRequest {

    @Size(max = 128, message = "Name must not exceed 128 characters")
    private String name;
    private boolean namePresent;

    private String goal;
    private boolean goalPresent;

    private LocalDate startDate;
    private boolean startDatePresent;

    private LocalDate endDate;
    private boolean endDatePresent;

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    @JsonSetter("goal")
    public void setGoal(String goal) {
        this.goal = goal;
        this.goalPresent = true;
    }

    @JsonSetter("startDate")
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        this.startDatePresent = true;
    }

    @JsonSetter("endDate")
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        this.endDatePresent = true;
    }

    @AssertTrue(message = "Name must not be blank")
    public boolean isNameValid() {
        return !namePresent || (name != null && !name.isBlank());
    }

    @AssertTrue(message = "End date must be greater than or equal to start date")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
