package com.scrumify.scrumify.domain.exception;

public class CommentForbiddenException extends ForbiddenException {
    public CommentForbiddenException() {
        super("core.comment.insufficient_permission", "You do not have permission to modify this comment");
    }
}
