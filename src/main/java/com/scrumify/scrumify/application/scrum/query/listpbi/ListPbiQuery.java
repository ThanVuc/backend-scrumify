package com.scrumify.scrumify.application.scrum.query.listpbi;

import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public record ListPbiQuery(
        UUID projectId,
        PbiStatus status,
        UUID epicId,
        boolean unassignedEpic,
        String search,
        int page,
        int size,
        boolean pageIgnore) {
}
