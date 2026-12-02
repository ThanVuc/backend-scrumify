package com.scrumify.scrumify.domain.exception;

public class TaskNotFoundException extends ResourceNotFoundException {
    public TaskNotFoundException() {
        super("core.task.not_found", "Task not found");
    }
}
