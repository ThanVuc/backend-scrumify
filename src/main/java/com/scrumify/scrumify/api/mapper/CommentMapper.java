package com.scrumify.scrumify.api.mapper;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.comment.CreateCommentRequest;
import com.scrumify.scrumify.api.dto.request.comment.UpdateCommentRequest;
import com.scrumify.scrumify.api.dto.response.comment.CommentListResponse;
import com.scrumify.scrumify.api.dto.response.comment.CommentResponse;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommand;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommand;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommand;

public final class CommentMapper {
    private CommentMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateCommentCommand toCreateCommentCommand(UUID taskId, CreateCommentRequest request) {
        return new CreateCommentCommand(taskId, request.content());
    }

    public static CreatePbiCommentCommand toCreatePbiCommentCommand(UUID pbiId, CreateCommentRequest request) {
        return new CreatePbiCommentCommand(pbiId, request.content());
    }

    public static UpdateCommentCommand toUpdateCommentCommand(UUID commentId, UpdateCommentRequest request) {
        return new UpdateCommentCommand(commentId, request.content());
    }

    public static CommentResponse toCommentResponse(CommentResult result) {
        return new CommentResponse(
                result.id(),
                result.pbiId(),
                result.taskId(),
                new CommentResponse.UserSummary(result.userId(), result.userName()),
                result.content(),
                result.createdAt(),
                result.updatedAt());
    }

    public static CommentListResponse toCommentListResponse(List<CommentResult> results) {
        return new CommentListResponse(results.stream().map(CommentMapper::toCommentResponse).toList());
    }
}
