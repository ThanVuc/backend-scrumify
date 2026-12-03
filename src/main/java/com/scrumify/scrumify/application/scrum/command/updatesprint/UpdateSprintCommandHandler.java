package com.scrumify.scrumify.application.scrum.command.updatesprint;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.InvalidSprintDateRangeException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintCompletedException;
import com.scrumify.scrumify.domain.exception.SprintDateModificationNotAllowedException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateSprintCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;

    public UpdateSprintCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
    }

    @Transactional
    public SprintResult handle(UpdateSprintCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var sprint = sprintRepository.findByIdAndProjectIdWithCreator(command.sprintId(), command.projectId())
                .orElseThrow(SprintNotFoundException::new);

        if (sprint.getStatus() == SprintStatus.COMPLETED) {
            throw new SprintCompletedException();
        }

        if ((command.startDatePresent() || command.endDatePresent())
                && sprint.getStatus() != SprintStatus.PLANNED) {
            throw new SprintDateModificationNotAllowedException();
        }

        LocalDate effectiveStartDate = command.startDatePresent() ? command.startDate() : sprint.getStartDate();
        LocalDate effectiveEndDate = command.endDatePresent() ? command.endDate() : sprint.getEndDate();
        if (effectiveStartDate != null
                && effectiveEndDate != null
                && effectiveEndDate.isBefore(effectiveStartDate)) {
            throw new InvalidSprintDateRangeException();
        }

        if (command.namePresent() && command.name() != null) {
            sprint.setName(command.name().trim());
        }
        if (command.goalPresent()) {
            sprint.setGoal(command.goal());
        }
        if (command.startDatePresent()) {
            sprint.setStartDate(command.startDate());
        }
        if (command.endDatePresent()) {
            sprint.setEndDate(command.endDate());
        }

        sprint.touchUpdatedAt();
        var saved = sprintRepository.save(sprint);
        return SprintResult.from(saved);
    }
}
