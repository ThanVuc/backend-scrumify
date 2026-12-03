package com.scrumify.scrumify.application.scrum.command.createsprint;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.InvalidSprintDateRangeException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateSprintCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;

    public CreateSprintCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
    }

    @Transactional
    public SprintResult handle(CreateSprintCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var creator = userRepository.findById(claim.id())
                .orElseThrow(UserNotFoundException::new);

        if (command.startDate() != null
                && command.endDate() != null
                && command.endDate().isBefore(command.startDate())) {
            throw new InvalidSprintDateRangeException();
        }

        var project = projectRepository.findByIdAndUserIdForUpdate(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        int issueNumber = project.getNextIssueNumber();
        project.setNextIssueNumber(issueNumber + 1);
        projectRepository.save(project);

        var sprint = new Sprint();
        sprint.setProject(project);
        sprint.setCreatedBy(creator);
        sprint.setCode(project.getCodePrefix() + "-" + issueNumber);
        sprint.setName(command.name().trim());
        sprint.setGoal(command.goal());
        sprint.setStatus(SprintStatus.PLANNED);
        sprint.setStartDate(command.startDate());
        sprint.setEndDate(command.endDate());
        sprint.setCompletedAt(null);

        var saved = sprintRepository.save(sprint);
        return SprintResult.from(saved);
    }
}
