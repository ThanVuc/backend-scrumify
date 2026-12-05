package com.scrumify.scrumify.application.scrum.query.listtask;

import java.util.UUID;

public enum TaskSort {
    POSITION_ASC,
    POSITION_DESC,
    UPDATED_AT_ASC,
    UPDATED_AT_DESC;

    public static TaskSort fromParam(String sort, UUID sprintId) {
        if (sort == null || sort.isBlank()) {
            return sprintId != null ? POSITION_ASC : UPDATED_AT_DESC;
        }
        return switch (sort) {
            case "position" -> POSITION_ASC;
            case "-position" -> POSITION_DESC;
            case "updatedAt" -> UPDATED_AT_ASC;
            case "-updatedAt" -> UPDATED_AT_DESC;
            default -> throw new IllegalArgumentException("Unsupported sort: " + sort);
        };
    }
}
