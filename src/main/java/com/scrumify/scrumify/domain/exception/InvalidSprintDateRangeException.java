package com.scrumify.scrumify.domain.exception;

public class InvalidSprintDateRangeException extends BusinessValidationException {
    public InvalidSprintDateRangeException() {
        super("core.sprint.invalid_date_range", "Sprint endDate must be greater than or equal to startDate");
    }
}
