package com.scrumify.scrumify.application.scrum.command.createcomment;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.comment.Comment;

public record CommentResult(
        UUID id,
        UUID pbiId,
        UUID taskId,
        UUID userId,
        String userName,
        String content,
        Instant createdAt,
        Instant updatedAt) {

    public static CommentResult from(Comment comment) {
        return new CommentResult(
                comment.getId(),
                comment.getPbi() == null ? null : comment.getPbi().getId(),
                comment.getTask() == null ? null : comment.getTask().getId(),
                comment.getUser().getId(),
                comment.getUser().getFullName(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt());
    }
}
