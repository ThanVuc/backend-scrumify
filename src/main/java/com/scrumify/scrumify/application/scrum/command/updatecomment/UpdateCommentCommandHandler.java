package com.scrumify.scrumify.application.scrum.command.updatecomment;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.domain.exception.CommentForbiddenException;
import com.scrumify.scrumify.domain.exception.CommentNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateCommentCommandHandler {
    private final CurrentUserService currentUserService;
    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;

    public UpdateCommentCommandHandler(
            CurrentUserService currentUserService,
            CommentRepository commentRepository,
            MemberRepository memberRepository) {
        this.currentUserService = currentUserService;
        this.commentRepository = commentRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public CommentResult handle(UpdateCommentCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var comment = commentRepository.findById(command.commentId())
                .orElseThrow(CommentNotFoundException::new);

        UUID projectId;
        boolean locked;
        if (comment.getTask() != null) {
            var task = comment.getTask();
            if (task.getArchivedAt() != null) {
                throw new TaskNotFoundException();
            }
            projectId = task.getPbi().getBacklog().getProject().getId();
            locked = task.getPbi().isLocked();
        } else if (comment.getPbi() != null) {
            var pbi = comment.getPbi();
            if (pbi.getArchivedAt() != null) {
                throw new PbiNotFoundException();
            }
            projectId = pbi.getBacklog().getProject().getId();
            locked = pbi.isLocked();
        } else {
            throw new CommentNotFoundException();
        }

        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new CommentNotFoundException();
        }
        if (locked) {
            throw new PbiLockedException();
        }

        if (!comment.getUser().getId().equals(claim.id())) {
            throw new CommentForbiddenException();
        }

        comment.setContent(command.content().trim());
        comment.touchUpdatedAt();
        return CommentResult.from(commentRepository.save(comment));
    }
}
