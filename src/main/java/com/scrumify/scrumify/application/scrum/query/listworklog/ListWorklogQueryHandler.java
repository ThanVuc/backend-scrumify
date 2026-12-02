package com.scrumify.scrumify.application.scrum.query.listworklog;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListWorklogQueryHandler {
    private final CurrentUserService currentUserService;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final WorklogRepository worklogRepository;

    public ListWorklogQueryHandler(
            CurrentUserService currentUserService,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            WorklogRepository worklogRepository) {
        this.currentUserService = currentUserService;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.worklogRepository = worklogRepository;
    }

    @Transactional(readOnly = true)
    public List<WorklogResult> handle(UUID taskId) {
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

        return worklogRepository.findByTaskIdOrderByCreatedAtDesc(task.getId()).stream()
                .map(WorklogResult::from)
                .toList();
    }
}
