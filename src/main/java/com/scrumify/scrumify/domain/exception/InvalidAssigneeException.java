package com.scrumify.scrumify.domain.exception;

public class InvalidAssigneeException extends BusinessValidationException {
    public InvalidAssigneeException() {
        super("core.task.invalid_assignee", "Assignee must be an active member of the project");
    }
}
