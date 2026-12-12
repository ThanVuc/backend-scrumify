package com.scrumify.scrumify.application.retrospective.command.removereflectionitem;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.exception.RetrospectiveItemNotFoundException;
import com.scrumify.scrumify.domain.exception.RetrospectiveNotFoundException;

@Service
public class RemoveReflectionItemCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final SprintRetrospectiveRepository retrospectiveRepository;
    private final RetrospectiveItemRepository itemRepository;
    private final RetrospectiveActionItemRepository actionItemRepository;

    public RemoveReflectionItemCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            SprintRetrospectiveRepository retrospectiveRepository,
            RetrospectiveItemRepository itemRepository,
            RetrospectiveActionItemRepository actionItemRepository) {
        this.accessGuard = accessGuard;
        this.retrospectiveRepository = retrospectiveRepository;
        this.itemRepository = itemRepository;
        this.actionItemRepository = actionItemRepository;
    }

    @Transactional
    public void handle(RemoveReflectionItemCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectOwner(command.projectId(), userId);
        accessGuard.requireSprintInProject(command.sprintId(), command.projectId());

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(command.sprintId())
                .orElseThrow(RetrospectiveNotFoundException::new);
        accessGuard.requireWizardReady(command.projectId(), retro);

        RetrospectiveItem item = itemRepository.findByIdAndRetrospectiveId(command.itemId(), retro.getId())
                .orElseThrow(RetrospectiveItemNotFoundException::new);

        actionItemRepository.deleteByImprovementItemId(item.getId());
        item.setDismissed(true);
        itemRepository.save(item);
    }
}
