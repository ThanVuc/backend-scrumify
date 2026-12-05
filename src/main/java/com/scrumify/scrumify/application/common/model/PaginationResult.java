package com.scrumify.scrumify.application.common.model;

public record PaginationResult(int page, int size, long total, int totalPages) {
    public static PaginationResult of(int page, int size, long total) {
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / size);
        return new PaginationResult(page, size, total, totalPages);
    }
}
