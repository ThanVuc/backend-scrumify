package com.scrumify.scrumify.domain.exception;

public class ChecklistNotFoundException extends ResourceNotFoundException {
    public ChecklistNotFoundException() {
        super("core.checklist.not_found", "Checklist not found");
    }
}
