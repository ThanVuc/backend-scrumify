package com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.domain.exception.RetrospectiveActionItemNotFoundException;

@Service
public class UpdateActionItemStatusCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final RetrospectiveActionItemRepository actionItemRepository;

    public UpdateActionItemStatusCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            RetrospectiveActionItemRepository actionItemRepository) {
        this.accessGuard = accessGuard;
        this.actionItemRepository = actionItemRepository;
    }

    @Transactional
    public ActionItemResult handle(UpdateActionItemStatusCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectMember(command.projectId(), userId);

        RetrospectiveActionItem actionItem = actionItemRepository
                .findByIdAndProjectId(command.actionItemId(), command.projectId())
                .orElseThrow(RetrospectiveActionItemNotFoundException::new);

        actionItem.setStatus(command.status());
        actionItem.setCompletedAt(command.status() == ActionItemStatus.DONE ? Instant.now() : null);
        actionItem.touchUpdatedAt();

        return ActionItemResult.from(actionItemRepository.save(actionItem));
    }
}
