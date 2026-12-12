package com.scrumify.scrumify.application.scrum.command.createtask;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateTaskCommandHandler {
    private static final int POSITION_STEP = 1000;

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final PbiRepository pbiRepository;
    private final MemberRepository memberRepository;
    private final TaskRepository taskRepository;

    public CreateTaskCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            PbiRepository pbiRepository,
            MemberRepository memberRepository,
            TaskRepository taskRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.pbiRepository = pbiRepository;
        this.memberRepository = memberRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public TaskItemResult handle(CreateTaskCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var creator = userRepository.findById(claim.id())
                .orElseThrow(UserNotFoundException::new);

        var project = projectRepository.findByIdAndUserIdForUpdate(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var pbi = pbiRepository.findActiveById(command.pbiId())
                .orElseThrow(PbiNotFoundException::new);

        var projectId = project.getId();
        if (!pbi.getBacklog().getProject().getId().equals(projectId)) {
            throw new PbiNotFoundException();
        }
        if (pbi.isLocked()) {
            throw new PbiLockedException();
        }

        User assignee = null;
        if (command.assigneeId() != null) {
            assignee = userRepository.findById(command.assigneeId())
                    .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                    .orElseThrow(InvalidAssigneeException::new);
            if (!memberRepository.existsByProjectIdAndUserId(projectId, assignee.getId())) {
                throw new InvalidAssigneeException();
            }
        }

        int issueNumber = project.getNextIssueNumber();
        project.setNextIssueNumber(issueNumber + 1);
        projectRepository.save(project);

        UUID sprintId = pbi.getSprint() == null ? null : pbi.getSprint().getId();
        int nextPosition = taskRepository.findMaxPositionInColumn(projectId, sprintId, TaskStatus.TODO)
                .map(max -> max + POSITION_STEP)
                .orElse(POSITION_STEP);

        var task = new Task();
        task.setPbi(pbi);
        task.setCreatedBy(creator);
        task.setAssignee(assignee);
        task.setCode(project.getCodePrefix() + "-" + issueNumber);
        task.setTitle(command.title().trim());
        task.setDescription(command.description());
        task.setStatus(TaskStatus.TODO);
        task.setDebt(Boolean.TRUE.equals(command.isDebt()));
        task.setWorkType(command.workType() != null ? command.workType() : TaskWorkType.DEVELOPMENT);
        task.setStartDate(command.startDate());
        task.setDueDate(command.dueDate());
        task.setPriority(command.priority());
        task.setPosition(nextPosition);
        task.setEstimatedTimeHour(command.estimatedTimeHour());

        var savedTask = taskRepository.save(task);
        return TaskItemResult.from(savedTask);
    }
}
