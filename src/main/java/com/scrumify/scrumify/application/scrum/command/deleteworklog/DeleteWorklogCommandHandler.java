package com.scrumify.scrumify.application.scrum.command.deleteworklog;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;
import com.scrumify.scrumify.domain.exception.WorklogNotFoundException;

@Service
public class DeleteWorklogCommandHandler {
    private final CurrentUserService currentUserService;
    private final WorklogRepository worklogRepository;
    private final MemberRepository memberRepository;

    public DeleteWorklogCommandHandler(
            CurrentUserService currentUserService,
            WorklogRepository worklogRepository,
            MemberRepository memberRepository) {
        this.currentUserService = currentUserService;
        this.worklogRepository = worklogRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public void handle(UUID worklogId) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var worklog = worklogRepository.findById(worklogId)
                .orElseThrow(WorklogNotFoundException::new);

        var task = worklog.getTask();
        if (task.getArchivedAt() != null) {
            throw new TaskNotFoundException();
        }

        var projectId = task.getPbi().getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new WorklogNotFoundException();
        }
        if (task.getPbi().isLocked()) {
            throw new PbiLockedException();
        }

        worklogRepository.delete(worklog);
    }
}
