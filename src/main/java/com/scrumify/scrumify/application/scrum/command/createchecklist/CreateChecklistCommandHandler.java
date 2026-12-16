package com.scrumify.scrumify.application.scrum.command.createchecklist;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.checklist.Checklist;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateChecklistCommandHandler {
    private final CurrentUserService currentUserService;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final ChecklistRepository checklistRepository;

    public CreateChecklistCommandHandler(
            CurrentUserService currentUserService,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            ChecklistRepository checklistRepository) {
        this.currentUserService = currentUserService;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.checklistRepository = checklistRepository;
    }

    @Transactional
    public ChecklistResult handle(CreateChecklistCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var task = taskRepository.findActiveById(command.taskId())
                .orElseThrow(TaskNotFoundException::new);

        var projectId = task.getPbi().getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new TaskNotFoundException();
        }
        if (task.getPbi().isLocked()) {
            throw new PbiLockedException();
        }

        var checklist = new Checklist();
        checklist.setTask(task);
        checklist.setName(command.name().trim());
        checklist.setDone(false);

        return ChecklistResult.from(checklistRepository.save(checklist));
    }
}
