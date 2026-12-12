package com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus;

import java.util.UUID;

import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;

public record UpdateActionItemStatusCommand(
        UUID projectId,
        UUID actionItemId,
        ActionItemStatus status) {
}
