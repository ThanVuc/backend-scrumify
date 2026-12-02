package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.domain.entity.comment.Comment;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaCommentRepository;

@Repository
public class CommentRepositoryImpl implements CommentRepository {
    private final JpaCommentRepository jpaCommentRepository;

    public CommentRepositoryImpl(JpaCommentRepository jpaCommentRepository) {
        this.jpaCommentRepository = jpaCommentRepository;
    }

    @Override
    public Comment save(Comment comment) {
        return jpaCommentRepository.save(comment);
    }

    @Override
    public Optional<Comment> findById(UUID commentId) {
        return jpaCommentRepository.findByIdWithUserTaskAndProject(commentId);
    }

    @Override
    public List<Comment> findByTaskIdOrderByCreatedAtAsc(UUID taskId) {
        return jpaCommentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
    }

    @Override
    public List<Comment> findByPbiIdOrderByCreatedAtAsc(UUID pbiId) {
        return jpaCommentRepository.findByPbiIdOrderByCreatedAtAsc(pbiId);
    }

    @Override
    public void delete(Comment comment) {
        jpaCommentRepository.delete(comment);
    }
}
