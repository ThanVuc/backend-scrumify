package com.scrumify.scrumify.application.scrum.query.detailtask;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createchecklist.ChecklistResult;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DetailTaskQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ChecklistRepository checklistRepository;
    private final WorklogRepository worklogRepository;
    private final CommentRepository commentRepository;

    public DetailTaskQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            ChecklistRepository checklistRepository,
            WorklogRepository worklogRepository,
            CommentRepository commentRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.checklistRepository = checklistRepository;
        this.worklogRepository = worklogRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public TaskDetailResult handle(DetailTaskQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var task = taskRepository.findActiveById(query.taskId())
                .orElseThrow(TaskNotFoundException::new);

        if (!task.getPbi().getBacklog().getProject().getId().equals(query.projectId())) {
            throw new TaskNotFoundException();
        }

        var checklists = checklistRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
                .map(ChecklistResult::from)
                .toList();
        var worklogs = worklogRepository.findByTaskIdOrderByCreatedAtDesc(task.getId()).stream()
                .map(WorklogResult::from)
                .toList();
        var comments = commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
                .map(CommentResult::from)
                .toList();
        BigDecimal loggedHours = worklogs.stream()
                .map(WorklogResult::timeHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TaskDetailResult(
                TaskItemResult.from(task, loggedHours),
                checklists,
                worklogs,
                comments);
    }
}
