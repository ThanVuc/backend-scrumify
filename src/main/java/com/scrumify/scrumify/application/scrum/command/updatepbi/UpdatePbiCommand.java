package com.scrumify.scrumify.application.scrum.command.updatepbi;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public record UpdatePbiCommand(
        UUID pbiId,
        boolean titlePresent,
        String title,
        boolean descriptionPresent,
        String description,
        boolean priorityPresent,
        PbiPriority priority,
        boolean storyPointsPresent,
        Integer storyPoints,
        boolean epicIdPresent,
        UUID epicId,
        boolean statusPresent,
        PbiStatus status,
        boolean sprintIdPresent,
        UUID sprintId,
        boolean linkedPbiIdsPresent,
        List<UUID> linkedPbiIds,
        Boolean moveToTop,
        Boolean archived) {
}
