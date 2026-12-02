package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.scrumify.scrumify.domain.entity.comment.Comment;

public interface JpaCommentRepository extends JpaRepository<Comment, UUID> {
    @Query("""
            select c from Comment c
            join fetch c.user
            left join fetch c.task t
            left join fetch t.pbi p
            left join fetch p.backlog b
            left join fetch b.project
            left join fetch c.pbi pb
            left join fetch pb.backlog pbBacklog
            left join fetch pbBacklog.project
            where c.id = :commentId
            """)
    Optional<Comment> findByIdWithUserTaskAndProject(@Param("commentId") UUID commentId);

    @Query("""
            select c from Comment c
            join fetch c.user
            where c.task.id = :taskId
            order by c.createdAt asc
            """)
    List<Comment> findByTaskIdOrderByCreatedAtAsc(@Param("taskId") UUID taskId);

    @Query("""
            select c from Comment c
            join fetch c.user
            where c.pbi.id = :pbiId
            order by c.createdAt asc
            """)
    List<Comment> findByPbiIdOrderByCreatedAtAsc(@Param("pbiId") UUID pbiId);
}
