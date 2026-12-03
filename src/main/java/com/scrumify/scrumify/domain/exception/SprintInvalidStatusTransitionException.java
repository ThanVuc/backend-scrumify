package com.scrumify.scrumify.domain.exception;

public class SprintInvalidStatusTransitionException extends BusinessValidationException {
    public SprintInvalidStatusTransitionException(String detail) {
        super("core.sprint.invalid_status_transition", detail);
    }
}
