package com.scrumify.scrumify.application.scrum.query.listpbi;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.common.model.PaginationResult;

public record BacklogResult(
        UUID id,
        UUID projectId,
        List<PbiResult> pbis,
        PaginationResult pagination) {
}
