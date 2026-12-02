package com.scrumify.scrumify.domain.exception;

public class CommentNotFoundException extends ResourceNotFoundException {
    public CommentNotFoundException() {
        super("core.comment.not_found", "Comment not found");
    }
}
