package com.scrumify.scrumify.domain.exception;

public class RetrospectiveNotFoundException extends ResourceNotFoundException {
    public RetrospectiveNotFoundException() {
        super("retrospective.session.not_found", "Retrospective session not found");
    }
}
