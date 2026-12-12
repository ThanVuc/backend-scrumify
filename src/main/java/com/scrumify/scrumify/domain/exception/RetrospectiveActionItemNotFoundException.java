package com.scrumify.scrumify.domain.exception;

public class RetrospectiveActionItemNotFoundException extends ResourceNotFoundException {
    public RetrospectiveActionItemNotFoundException() {
        super("retrospective.action_item.not_found", "Retrospective action item not found");
    }
}
