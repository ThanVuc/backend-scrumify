package com.scrumify.scrumify.domain.exception;

public class SprintActiveAlreadyExistsException extends ConflictException {
    public SprintActiveAlreadyExistsException() {
        super("core.sprint.active_already_exists", "Another active sprint already exists in this project");
    }
}
