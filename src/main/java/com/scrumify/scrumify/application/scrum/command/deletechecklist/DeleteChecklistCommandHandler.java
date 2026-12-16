package com.scrumify.scrumify.application.scrum.command.deletechecklist;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.domain.exception.ChecklistNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DeleteChecklistCommandHandler {
    private final CurrentUserService currentUserService;
    private final ChecklistRepository checklistRepository;
    private final MemberRepository memberRepository;

    public DeleteChecklistCommandHandler(
            CurrentUserService currentUserService,
            ChecklistRepository checklistRepository,
            MemberRepository memberRepository) {
        this.currentUserService = currentUserService;
        this.checklistRepository = checklistRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public void handle(UUID checklistId) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var checklist = checklistRepository.findById(checklistId)
                .orElseThrow(ChecklistNotFoundException::new);

        var task = checklist.getTask();
        if (task.getArchivedAt() != null) {
            throw new TaskNotFoundException();
        }

        var projectId = task.getPbi().getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new ChecklistNotFoundException();
        }
        if (task.getPbi().isLocked()) {
            throw new PbiLockedException();
        }

        checklistRepository.delete(checklist);
    }
}
