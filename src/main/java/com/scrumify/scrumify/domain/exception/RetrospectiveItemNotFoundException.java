package com.scrumify.scrumify.domain.exception;

public class RetrospectiveItemNotFoundException extends ResourceNotFoundException {
    public RetrospectiveItemNotFoundException() {
        super("retrospective.item.not_found", "Retrospective item not found");
    }
}
