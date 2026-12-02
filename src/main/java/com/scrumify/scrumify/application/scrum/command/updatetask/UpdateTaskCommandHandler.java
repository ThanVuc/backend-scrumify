package com.scrumify.scrumify.application.scrum.command.updatetask;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateTaskCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final PbiRepository pbiRepository;
    private final UserRepository userRepository;

    public UpdateTaskCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            PbiRepository pbiRepository,
            UserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.pbiRepository = pbiRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TaskItemResult handle(UpdateTaskCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var task = taskRepository.findById(command.taskId())
                .orElseThrow(TaskNotFoundException::new);

        if (!task.getPbi().getBacklog().getProject().getId().equals(command.projectId())) {
            throw new TaskNotFoundException();
        }

        if (Boolean.TRUE.equals(command.archived())) {
            if (task.getArchivedAt() == null) {
                task.setArchivedAt(Instant.now());
                task.touchUpdatedAt();
                task = taskRepository.save(task);
            }
            return TaskItemResult.from(task);
        }

        if (task.getArchivedAt() != null) {
            throw new TaskNotFoundException();
        }

        if (command.pbiIdPresent() && command.pbiId() != null) {
            var targetPbi = pbiRepository.findActiveById(command.pbiId())
                    .orElseThrow(PbiNotFoundException::new);
            if (!targetPbi.getBacklog().getProject().getId().equals(command.projectId())) {
                throw new PbiNotFoundException();
            }
            task.setPbi(targetPbi);
        }

        if (command.assigneeIdPresent()) {
            if (command.assigneeId() == null) {
                task.setAssignee(null);
            } else {
                var assignee = userRepository.findById(command.assigneeId())
                        .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                        .orElseThrow(InvalidAssigneeException::new);
                if (!memberRepository.existsByProjectIdAndUserId(command.projectId(), assignee.getId())) {
                    throw new InvalidAssigneeException();
                }
                task.setAssignee(assignee);
            }
        }

        if (command.titlePresent()) {
            task.setTitle(command.title().trim());
        }
        if (command.descriptionPresent()) {
            task.setDescription(command.description());
        }
        if (command.statusPresent()) {
            task.setStatus(command.status());
        }
        if (command.isDebtPresent()) {
            task.setDebt(Boolean.TRUE.equals(command.isDebt()));
        }
        if (command.startDatePresent()) {
            task.setStartDate(command.startDate());
        }
        if (command.dueDatePresent()) {
            task.setDueDate(command.dueDate());
        }
        if (command.priorityPresent()) {
            task.setPriority(command.priority());
        }
        if (command.estimatedTimeHourPresent()) {
            task.setEstimatedTimeHour(command.estimatedTimeHour());
        }

        task.touchUpdatedAt();
        var savedTask = taskRepository.save(task);
        return TaskItemResult.from(savedTask);
    }
}
