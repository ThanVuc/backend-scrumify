package com.scrumify.scrumify.domain.enums.guidance;

public enum StarterStep {
    CREATE_PROJECT("Create Project", "Project workspace and Product Backlog are initialized."),
    ADD_PBIS("Add PBIs", "Add Product Backlog Items to capture upcoming product work."),
    BREAK_INTO_TASKS("Break into Tasks", "Break PBIs down into smaller actionable Tasks."),
    START_SPRINT("Start Sprint", "Plan PBIs and start your first Sprint."),
    DAILY_NOTE("Daily Note", "Save a shared Project Daily Note to align on progress and next steps."),
    RETROSPECTIVE("Retrospective", "Complete a Sprint Retrospective to review feedback and define action items.");

    private final String title;
    private final String description;

    StarterStep(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
