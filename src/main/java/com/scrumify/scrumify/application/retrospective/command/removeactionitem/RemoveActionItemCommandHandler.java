package com.scrumify.scrumify.application.retrospective.command.removeactionitem;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.exception.RetrospectiveActionItemNotFoundException;
import com.scrumify.scrumify.domain.exception.RetrospectiveNotFoundException;

@Service
public class RemoveActionItemCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final SprintRetrospectiveRepository retrospectiveRepository;
    private final RetrospectiveActionItemRepository actionItemRepository;

    public RemoveActionItemCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            SprintRetrospectiveRepository retrospectiveRepository,
            RetrospectiveActionItemRepository actionItemRepository) {
        this.accessGuard = accessGuard;
        this.retrospectiveRepository = retrospectiveRepository;
        this.actionItemRepository = actionItemRepository;
    }

    @Transactional
    public void handle(RemoveActionItemCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectOwner(command.projectId(), userId);
        accessGuard.requireSprintInProject(command.sprintId(), command.projectId());

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(command.sprintId())
                .orElseThrow(RetrospectiveNotFoundException::new);
        accessGuard.requireWizardReady(command.projectId(), retro);

        RetrospectiveActionItem actionItem = actionItemRepository
                .findByIdAndRetrospectiveId(command.actionItemId(), retro.getId())
                .orElseThrow(RetrospectiveActionItemNotFoundException::new);

        actionItemRepository.delete(actionItem);
    }
}
