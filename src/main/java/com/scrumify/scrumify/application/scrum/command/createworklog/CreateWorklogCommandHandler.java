package com.scrumify.scrumify.application.scrum.command.createworklog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateWorklogCommandHandler {
    private final CurrentUserService currentUserService;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorklogRepository worklogRepository;

    public CreateWorklogCommandHandler(
            CurrentUserService currentUserService,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            UserRepository userRepository,
            WorklogRepository worklogRepository) {
        this.currentUserService = currentUserService;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.worklogRepository = worklogRepository;
    }

    @Transactional
    public WorklogResult handle(CreateWorklogCommand command) {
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

        var assignee = userRepository.findById(command.assigneeId())
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(InvalidAssigneeException::new);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, assignee.getId())) {
            throw new InvalidAssigneeException();
        }

        var worklog = new Worklog();
        worklog.setTask(task);
        worklog.setAssignee(assignee);
        worklog.setTimeHours(command.timeHours());
        worklog.setLogDate(command.logDate());
        worklog.setDescription(command.description());

        return WorklogResult.from(worklogRepository.save(worklog));
    }
}
