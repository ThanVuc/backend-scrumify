package com.scrumify.scrumify.application.retrospective.command.completeretrospective;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.exception.RetrospectiveNotFoundException;

@Service
public class CompleteRetrospectiveCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final SprintRetrospectiveRepository retrospectiveRepository;

    public CompleteRetrospectiveCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            SprintRetrospectiveRepository retrospectiveRepository) {
        this.accessGuard = accessGuard;
        this.retrospectiveRepository = retrospectiveRepository;
    }

    @Transactional
    public RetrospectiveStatusResult handle(CompleteRetrospectiveCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectOwner(command.projectId(), userId);
        accessGuard.requireSprintInProject(command.sprintId(), command.projectId());

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(command.sprintId())
                .orElseThrow(RetrospectiveNotFoundException::new);
        accessGuard.requireWizardReady(command.projectId(), retro);

        Instant now = Instant.now();
        retro.setStatus(RetrospectiveStatus.COMPLETED);
        retro.setCompletedAt(now);
        retro.touchUpdatedAt();
        var saved = retrospectiveRepository.save(retro);

        return new RetrospectiveStatusResult(
                saved.getId(),
                saved.getStatus().name(),
                saved.getCompletedAt());
    }
}
