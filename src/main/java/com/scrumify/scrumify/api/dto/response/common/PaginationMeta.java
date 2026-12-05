package com.scrumify.scrumify.api.dto.response.common;

import com.scrumify.scrumify.application.common.model.PaginationResult;

public record PaginationMeta(int page, int size, long total, int totalPages) {
    public static PaginationMeta from(PaginationResult result) {
        return result == null
                ? null
                : new PaginationMeta(result.page(), result.size(), result.total(), result.totalPages());
    }
}
