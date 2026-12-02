package com.scrumify.scrumify.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.scrumify.scrumify.api.dto.request.comment.CreateCommentRequest;
import com.scrumify.scrumify.api.dto.request.comment.UpdateCommentRequest;
import com.scrumify.scrumify.api.dto.response.comment.CommentListResponse;
import com.scrumify.scrumify.api.dto.response.comment.CommentResponse;
import com.scrumify.scrumify.api.mapper.CommentMapper;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletecomment.DeleteCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.query.listcomment.ListCommentQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listpbicomment.ListPbiCommentQueryHandler;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class CommentController {
    private final CreatePbiCommentCommandHandler createPbiCommentCommandHandler;
    private final ListPbiCommentQueryHandler listPbiCommentQueryHandler;
    private final CreateCommentCommandHandler createCommentCommandHandler;
    private final ListCommentQueryHandler listCommentQueryHandler;
    private final UpdateCommentCommandHandler updateCommentCommandHandler;
    private final DeleteCommentCommandHandler deleteCommentCommandHandler;

    public CommentController(
            CreatePbiCommentCommandHandler createPbiCommentCommandHandler,
            ListPbiCommentQueryHandler listPbiCommentQueryHandler,
            CreateCommentCommandHandler createCommentCommandHandler,
            ListCommentQueryHandler listCommentQueryHandler,
            UpdateCommentCommandHandler updateCommentCommandHandler,
            DeleteCommentCommandHandler deleteCommentCommandHandler) {
        this.createPbiCommentCommandHandler = createPbiCommentCommandHandler;
        this.listPbiCommentQueryHandler = listPbiCommentQueryHandler;
        this.createCommentCommandHandler = createCommentCommandHandler;
        this.listCommentQueryHandler = listCommentQueryHandler;
        this.updateCommentCommandHandler = updateCommentCommandHandler;
        this.deleteCommentCommandHandler = deleteCommentCommandHandler;
    }

    @PostMapping("/pbis/{pbiId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public CommentResponse createPbiComment(
            @PathVariable UUID pbiId,
            @Valid @RequestBody CreateCommentRequest request) {
        var result = createPbiCommentCommandHandler.handle(
                CommentMapper.toCreatePbiCommentCommand(pbiId, request));
        return CommentMapper.toCommentResponse(result);
    }

    @GetMapping("/pbis/{pbiId}/comments")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public CommentListResponse listPbiComments(@PathVariable UUID pbiId) {
        var results = listPbiCommentQueryHandler.handle(pbiId);
        return CommentMapper.toCommentListResponse(results);
    }

    @PostMapping("/tasks/{taskId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public CommentResponse create(
            @PathVariable UUID taskId,
            @Valid @RequestBody CreateCommentRequest request) {
        var result = createCommentCommandHandler.handle(
                CommentMapper.toCreateCommentCommand(taskId, request));
        return CommentMapper.toCommentResponse(result);
    }

    @GetMapping("/tasks/{taskId}/comments")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public CommentListResponse list(@PathVariable UUID taskId) {
        var results = listCommentQueryHandler.handle(taskId);
        return CommentMapper.toCommentListResponse(results);
    }

    @PatchMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MEMBER')")
    public CommentResponse update(
            @PathVariable UUID commentId,
            @Valid @RequestBody UpdateCommentRequest request) {
        var result = updateCommentCommandHandler.handle(
                CommentMapper.toUpdateCommentCommand(commentId, request));
        return CommentMapper.toCommentResponse(result);
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MEMBER')")
    public void delete(@PathVariable UUID commentId) {
        deleteCommentCommandHandler.handle(commentId);
    }
}
