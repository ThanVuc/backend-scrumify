package com.scrumify.scrumify.application.scrum.query.detailpbi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiLinkRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DetailPbiQueryHandler {
    private final CurrentUserService currentUserService;
    private final PbiRepository pbiRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final WorklogRepository worklogRepository;
    private final PbiLinkRepository pbiLinkRepository;

    public DetailPbiQueryHandler(
            CurrentUserService currentUserService,
            PbiRepository pbiRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            CommentRepository commentRepository,
            WorklogRepository worklogRepository,
            PbiLinkRepository pbiLinkRepository) {
        this.currentUserService = currentUserService;
        this.pbiRepository = pbiRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.worklogRepository = worklogRepository;
        this.pbiLinkRepository = pbiLinkRepository;
    }

    @Transactional(readOnly = true)
    public PbiDetailResult handle(DetailPbiQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var pbi = pbiRepository.findActiveById(query.pbiId())
                .orElseThrow(PbiNotFoundException::new);

        var projectId = pbi.getBacklog().getProject().getId();
        projectRepository.findDetailByIdAndUserId(projectId, claim.id())
                .orElseThrow(PbiNotFoundException::new);

        var pbiResult = PbiResult.from(pbi, pbi.getSprint());
        List<Task> taskEntities = taskRepository.findActiveByPbiIdOrderByCreatedAtAsc(pbi.getId());
        Map<UUID, BigDecimal> loggedHoursByTaskId = taskEntities.isEmpty()
                ? Map.of()
                : worklogRepository.sumTimeHoursByTaskIdIn(taskEntities.stream().map(Task::getId).toList());
        var tasks = taskEntities.stream()
                .map(task -> TaskItemResult.from(task, loggedHoursByTaskId.getOrDefault(task.getId(), BigDecimal.ZERO)))
                .toList();
        var comments = commentRepository.findByPbiIdOrderByCreatedAtAsc(pbi.getId()).stream()
                .map(CommentResult::from)
                .toList();
        var linkedPbis = pbiLinkRepository.findByPbiIdOrderByCreatedAtDesc(pbi.getId()).stream()
                .map(link -> PbiLinkItemResult.from(link, pbi.getId()))
                .toList();

        return new PbiDetailResult(pbiResult, tasks, comments, linkedPbis);
    }
}
