package com.scrumify.scrumify.application.scrum.query.listpbi;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.application.scrum.repository.BacklogRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.exception.BacklogNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListPbiQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final BacklogRepository backlogRepository;
    private final PbiRepository pbiRepository;

    public ListPbiQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            BacklogRepository backlogRepository,
            PbiRepository pbiRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.backlogRepository = backlogRepository;
        this.pbiRepository = pbiRepository;
    }

    @Transactional(readOnly = true)
    public BacklogResult handle(ListPbiQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var backlog = backlogRepository.findByProjectId(query.projectId())
                .orElseThrow(BacklogNotFoundException::new);

        PageSlice<Pbi> slice = pbiRepository.findActiveByBacklogId(
                backlog.getId(),
                query.status(),
                query.epicId(),
                query.unassignedEpic(),
                query.search(),
                query.page(),
                query.size(),
                query.pageIgnore());

        List<PbiResult> pbiResults = slice.items().stream()
                .map(pbi -> PbiResult.from(pbi, pbi.getSprint()))
                .toList();

        return new BacklogResult(backlog.getId(), query.projectId(), pbiResults, slice.pagination());
    }
}
