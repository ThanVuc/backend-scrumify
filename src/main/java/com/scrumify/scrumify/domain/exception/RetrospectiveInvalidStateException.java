package com.scrumify.scrumify.domain.exception;

public class RetrospectiveInvalidStateException extends BusinessValidationException {
    public RetrospectiveInvalidStateException(String detail) {
        super("retrospective.session.invalid_state", detail);
    }
}
