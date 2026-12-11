package com.scrumify.scrumify.domain.exception;

public class ProjectForbiddenException extends ForbiddenException {
    public ProjectForbiddenException() {
        super("guidance.project.forbidden", "You do not have access to this project");
    }
}
