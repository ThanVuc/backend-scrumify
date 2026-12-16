package com.scrumify.scrumify.application.scrum.command.updateworklog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;
import com.scrumify.scrumify.domain.exception.WorklogNotFoundException;

@Service
public class UpdateWorklogCommandHandler {
    private final CurrentUserService currentUserService;
    private final WorklogRepository worklogRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    public UpdateWorklogCommandHandler(
            CurrentUserService currentUserService,
            WorklogRepository worklogRepository,
            MemberRepository memberRepository,
            UserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.worklogRepository = worklogRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WorklogResult handle(UpdateWorklogCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var worklog = worklogRepository.findById(command.worklogId())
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

        if (command.assigneeIdPresent() && command.assigneeId() != null) {
            var assignee = userRepository.findById(command.assigneeId())
                    .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                    .orElseThrow(InvalidAssigneeException::new);
            if (!memberRepository.existsByProjectIdAndUserId(projectId, assignee.getId())) {
                throw new InvalidAssigneeException();
            }
            worklog.setAssignee(assignee);
        }

        if (command.timeHoursPresent()) {
            worklog.setTimeHours(command.timeHours());
        }
        if (command.logDatePresent()) {
            worklog.setLogDate(command.logDate());
        }
        if (command.descriptionPresent()) {
            worklog.setDescription(command.description());
        }

        worklog.touchUpdatedAt();
        return WorklogResult.from(worklogRepository.save(worklog));
    }
}
