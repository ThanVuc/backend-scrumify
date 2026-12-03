package com.scrumify.scrumify.domain.exception;

public class SprintIdMismatchException extends BusinessValidationException {
    public SprintIdMismatchException() {
        super("core.sprint.id_mismatch", "Sprint ID in request body must match sprintId in URL path");
    }
}
