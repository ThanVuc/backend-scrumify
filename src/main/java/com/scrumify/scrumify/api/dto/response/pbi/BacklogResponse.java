package com.scrumify.scrumify.api.dto.response.pbi;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.response.common.PaginationMeta;

public record BacklogResponse(
        UUID id,
        UUID projectId,
        List<PbiResponse> pbis,
        PaginationMeta pagination) {
}
