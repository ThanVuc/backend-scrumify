package com.scrumify.scrumify.domain.exception;

public class SprintCompletedException extends BusinessValidationException {
    public SprintCompletedException() {
        super("scrum.sprint.completed", "Completed sprint cannot be modified");
    }
}
