package com.scrumify.scrumify.application.guidance.model;

import java.util.Locale;

public enum GuidanceContext {
    ALL,
    PBI,
    TASK,
    SPRINT;

    public static GuidanceContext from(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        return GuidanceContext.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
