package com.scrumify.scrumify.application.guidance.command.dismissstarterguideline;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.guidance.repository.StarterGuidelinePreferenceRepository;
import com.scrumify.scrumify.domain.entity.guidance.StarterGuidelineDismissal;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class DismissStarterGuidelineCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final DismissStarterGuidelineCommandValidator validator;
    private final StarterGuidelinePreferenceRepository preferenceRepository;

    public DismissStarterGuidelineCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            DismissStarterGuidelineCommandValidator validator,
            StarterGuidelinePreferenceRepository preferenceRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.validator = validator;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public StarterGuidelineDismissResult handle(DismissStarterGuidelineCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var project = validator.validate(command, claim.id());
        UUID projectId = project.getId();

        var existing = preferenceRepository.findByProjectIdAndUserId(projectId, claim.id());
        if (existing.isPresent()) {
            return new StarterGuidelineDismissResult(
                    projectId, claim.id(), true, existing.get().getDismissedAt());
        }

        var user = userRepository.findById(claim.id())
                .orElseThrow(UserNotFoundException::new);

        var dismissal = new StarterGuidelineDismissal();
        dismissal.setProject(project);
        dismissal.setUser(user);
        dismissal.setDismissedAt(Instant.now());

        var saved = preferenceRepository.save(dismissal);
        return new StarterGuidelineDismissResult(
                projectId, claim.id(), true, saved.getDismissedAt());
    }
}
