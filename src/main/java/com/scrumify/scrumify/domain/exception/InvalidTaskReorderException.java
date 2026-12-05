package com.scrumify.scrumify.domain.exception;

public class InvalidTaskReorderException extends BusinessValidationException {
    public InvalidTaskReorderException(String detail) {
        super("core.task.invalid_reorder_target", detail);
    }
}
