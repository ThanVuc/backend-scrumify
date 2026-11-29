package com.scrumify.scrumify.application.scrum.command.createepic;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.epic.Epic;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateEpicCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final EpicRepository epicRepository;

    public CreateEpicCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            EpicRepository epicRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.epicRepository = epicRepository;
    }

    @Transactional
    public EpicResult handle(CreateEpicCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var creator = userRepository.findById(claim.id())
                .orElseThrow(UserNotFoundException::new);

        var project = projectRepository.findByIdAndUserIdForUpdate(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        int issueNumber = project.getNextIssueNumber();
        project.setNextIssueNumber(issueNumber + 1);
        projectRepository.save(project);

        var epic = new Epic();
        epic.setProject(project);
        epic.setCreatedBy(creator);
        epic.setCode(project.getCodePrefix() + "-" + issueNumber);
        epic.setName(command.name().trim());
        epic.setDescription(command.description());

        var savedEpic = epicRepository.save(epic);
        return EpicResult.from(savedEpic);
    }
}
