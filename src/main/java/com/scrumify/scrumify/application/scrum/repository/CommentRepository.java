package com.scrumify.scrumify.application.scrum.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.comment.Comment;

public interface CommentRepository {
    Comment save(Comment comment);
    Optional<Comment> findById(UUID commentId);
    List<Comment> findByTaskIdOrderByCreatedAtAsc(UUID taskId);
    List<Comment> findByPbiIdOrderByCreatedAtAsc(UUID pbiId);
    void delete(Comment comment);
}
