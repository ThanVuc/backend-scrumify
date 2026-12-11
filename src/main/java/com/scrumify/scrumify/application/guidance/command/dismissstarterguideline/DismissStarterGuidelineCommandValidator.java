package com.scrumify.scrumify.application.guidance.command.dismissstarterguideline;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.exception.ProjectForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

@Component
public class DismissStarterGuidelineCommandValidator {
    private final ProjectRepository projectRepository;

    public DismissStarterGuidelineCommandValidator(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public Project validate(DismissStarterGuidelineCommand command, UUID userId) {
        if (command == null || command.projectId() == null) {
            throw new ProjectNotFoundException();
        }

        UUID projectId = command.projectId();
        var project = projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        projectRepository.findDetailByIdAndUserId(projectId, userId)
                .orElseThrow(ProjectForbiddenException::new);

        return project;
    }
}
