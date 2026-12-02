package com.scrumify.scrumify.application.scrum.query.detailpbi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DetailPbiQueryHandler {
    private final CurrentUserService currentUserService;
    private final PbiRepository pbiRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;

    public DetailPbiQueryHandler(
            CurrentUserService currentUserService,
            PbiRepository pbiRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            CommentRepository commentRepository) {
        this.currentUserService = currentUserService;
        this.pbiRepository = pbiRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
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
        var tasks = taskRepository.findActiveByPbiIdOrderByCreatedAtAsc(pbi.getId()).stream()
                .map(TaskItemResult::from)
                .toList();
        var comments = commentRepository.findByPbiIdOrderByCreatedAtAsc(pbi.getId()).stream()
                .map(CommentResult::from)
                .toList();

        return new PbiDetailResult(pbiResult, tasks, comments);
    }
}
