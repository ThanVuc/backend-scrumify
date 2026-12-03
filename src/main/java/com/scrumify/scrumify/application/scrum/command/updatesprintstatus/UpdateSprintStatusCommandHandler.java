package com.scrumify.scrumify.application.scrum.command.updatesprintstatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintActiveAlreadyExistsException;
import com.scrumify.scrumify.domain.exception.SprintInvalidStatusTransitionException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateSprintStatusCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final PbiRepository pbiRepository;

    public UpdateSprintStatusCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            PbiRepository pbiRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.pbiRepository = pbiRepository;
    }

    @Transactional
    public SprintStatusResult handle(UpdateSprintStatusCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var sprint = sprintRepository.findByIdAndProjectIdWithCreator(command.sprintId(), command.projectId())
                .orElseThrow(SprintNotFoundException::new);

        if (command.action() == SprintStatusAction.START) {
            if (sprint.getStatus() != SprintStatus.PLANNED) {
                throw new SprintInvalidStatusTransitionException("Only PLANNED sprints can be started");
            }
            if (sprintRepository.findActiveByProjectId(command.projectId()).isPresent()) {
                throw new SprintActiveAlreadyExistsException();
            }
            sprint.setStatus(SprintStatus.ACTIVE);
            sprint.touchUpdatedAt();
            var saved = sprintRepository.save(sprint);
            return new SprintStatusResult(SprintResult.from(saved), null, null);
        }

        if (sprint.getStatus() != SprintStatus.ACTIVE) {
            throw new SprintInvalidStatusTransitionException("Only ACTIVE sprints can be completed");
        }

        List<Pbi> sprintPbis = pbiRepository.findActiveBySprintId(sprint.getId());
        List<Pbi> doneEntities = new ArrayList<>();
        List<Pbi> unfinishedEntities = new ArrayList<>();
        for (Pbi pbi : sprintPbis) {
            if (pbi.getStatus() == PbiStatus.DONE) {
                doneEntities.add(pbi);
            } else {
                unfinishedEntities.add(pbi);
            }
        }

        for (Pbi unfinished : unfinishedEntities) {
            unfinished.setSprint(null);
            unfinished.touchUpdatedAt();
        }
        if (!unfinishedEntities.isEmpty()) {
            pbiRepository.saveAll(unfinishedEntities);
        }

        sprint.setStatus(SprintStatus.COMPLETED);
        sprint.setCompletedAt(Instant.now());
        sprint.touchUpdatedAt();
        var saved = sprintRepository.save(sprint);

        List<PbiResult> donePbis = doneEntities.stream()
                .map(p -> PbiResult.from(p, saved))
                .toList();
        List<PbiResult> unfinishedPbis = unfinishedEntities.stream()
                .map(p -> PbiResult.from(p, null))
                .toList();

        return new SprintStatusResult(SprintResult.from(saved), donePbis, unfinishedPbis);
    }
}
