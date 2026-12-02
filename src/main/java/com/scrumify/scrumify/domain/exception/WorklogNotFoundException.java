package com.scrumify.scrumify.domain.exception;

public class WorklogNotFoundException extends ResourceNotFoundException {
    public WorklogNotFoundException() {
        super("core.worklog.not_found", "Worklog not found");
    }
}
