package com.scrumify.scrumify.application.scrum.query.listcomment;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListCommentQueryHandler {
    private final CurrentUserService currentUserService;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;

    public ListCommentQueryHandler(
            CurrentUserService currentUserService,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            CommentRepository commentRepository) {
        this.currentUserService = currentUserService;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentResult> handle(UUID taskId) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var task = taskRepository.findActiveById(taskId)
                .orElseThrow(TaskNotFoundException::new);

        var projectId = task.getPbi().getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new TaskNotFoundException();
        }

        return commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
                .map(CommentResult::from)
                .toList();
    }
}
