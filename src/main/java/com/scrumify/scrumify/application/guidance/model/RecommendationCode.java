package com.scrumify.scrumify.application.guidance.model;

public enum RecommendationCode {
    PBI_MISSING_STORY_POINTS("PBI", GuidanceSeverity.WARNING, "PBI is missing story points"),
    PBI_NO_CHILD_TASKS("PBI", GuidanceSeverity.WARNING, "Sprint PBI has no child Tasks"),
    TASK_MISSING_ASSIGNEE("TASK", GuidanceSeverity.WARNING, "Task has no assignee"),
    TASK_MISSING_ESTIMATE("TASK", GuidanceSeverity.WARNING, "Task is missing time estimate"),
    TASK_HOURS_EXCEED_ESTIMATE("TASK", GuidanceSeverity.WARNING, "Logged hours exceed estimate"),
    SPRINT_MISSING_GOAL("SPRINT", GuidanceSeverity.WARNING, "Active Sprint is missing a Sprint Goal"),
    SPRINT_UNESTIMATED_PBIS("SPRINT", GuidanceSeverity.WARNING, "Sprint contains unestimated PBIs");

    private final String targetType;
    private final GuidanceSeverity defaultSeverity;
    private final String defaultTitle;

    RecommendationCode(String targetType, GuidanceSeverity defaultSeverity, String defaultTitle) {
        this.targetType = targetType;
        this.defaultSeverity = defaultSeverity;
        this.defaultTitle = defaultTitle;
    }

    public String getTargetType() {
        return targetType;
    }

    public GuidanceSeverity getDefaultSeverity() {
        return defaultSeverity;
    }

    public String getDefaultTitle() {
        return defaultTitle;
    }
}
