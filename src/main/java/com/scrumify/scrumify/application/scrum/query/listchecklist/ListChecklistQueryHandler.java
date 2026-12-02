package com.scrumify.scrumify.application.scrum.query.listchecklist;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createchecklist.ChecklistResult;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListChecklistQueryHandler {
    private final CurrentUserService currentUserService;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final ChecklistRepository checklistRepository;

    public ListChecklistQueryHandler(
            CurrentUserService currentUserService,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            ChecklistRepository checklistRepository) {
        this.currentUserService = currentUserService;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.checklistRepository = checklistRepository;
    }

    @Transactional(readOnly = true)
    public List<ChecklistResult> handle(UUID taskId) {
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

        return checklistRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
                .map(ChecklistResult::from)
                .toList();
    }
}
