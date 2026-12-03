package com.scrumify.scrumify.application.scrum.query.detailsprint;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DetailSprintQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;

    public DetailSprintQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
    }

    @Transactional(readOnly = true)
    public SprintDetailResult handle(DetailSprintQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var sprint = sprintRepository.findByIdAndProjectIdWithCreator(query.sprintId(), query.projectId())
                .orElseThrow(SprintNotFoundException::new);

        return new SprintDetailResult(SprintResult.from(sprint));
    }
}
