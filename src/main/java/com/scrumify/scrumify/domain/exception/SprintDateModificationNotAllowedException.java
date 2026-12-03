package com.scrumify.scrumify.domain.exception;

public class SprintDateModificationNotAllowedException extends BusinessValidationException {
    public SprintDateModificationNotAllowedException() {
        super("core.sprint.date_modification_not_allowed",
                "Sprint startDate and endDate can only be updated while the sprint is PLANNED");
    }
}
