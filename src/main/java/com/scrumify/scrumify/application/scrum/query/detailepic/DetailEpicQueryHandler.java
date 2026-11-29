package com.scrumify.scrumify.application.scrum.query.detailepic;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.exception.EpicNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DetailEpicQueryHandler {
    private final CurrentUserService currentUserService;
    private final EpicRepository epicRepository;
    private final ProjectRepository projectRepository;
    private final PbiRepository pbiRepository;

    public DetailEpicQueryHandler(
            CurrentUserService currentUserService,
            EpicRepository epicRepository,
            ProjectRepository projectRepository,
            PbiRepository pbiRepository) {
        this.currentUserService = currentUserService;
        this.epicRepository = epicRepository;
        this.projectRepository = projectRepository;
        this.pbiRepository = pbiRepository;
    }

    @Transactional(readOnly = true)
    public EpicDetailResult handle(DetailEpicQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var epic = epicRepository.findActiveById(query.epicId())
                .orElseThrow(EpicNotFoundException::new);

        var projectId = epic.getProject().getId();
        projectRepository.findDetailByIdAndUserId(projectId, claim.id())
                .orElseThrow(EpicNotFoundException::new);

        var backlogItems = pbiRepository.findActiveByEpicId(epic.getId()).stream()
                .map(pbi -> new EpicDetailResult.EpicBacklogItemResult(
                        pbi.getId(),
                        pbi.getTitle(),
                        pbi.getStatus().name(),
                        pbi.getCode(),
                        pbi.getStoryPoints()))
                .toList();

        var createdBy = epic.getCreatedBy() == null
                ? null
                : new EpicResult.UserSummaryResult(
                        epic.getCreatedBy().getId(),
                        epic.getCreatedBy().getFullName());

        return new EpicDetailResult(
                epic.getId(),
                projectId,
                epic.getCode(),
                epic.getName(),
                epic.getDescription(),
                backlogItems,
                createdBy,
                epic.getCreatedAt(),
                epic.getUpdatedAt(),
                epic.getArchivedAt());
    }
}
