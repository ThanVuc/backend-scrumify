package com.scrumify.scrumify.domain.exception;

public class DailyNoteVersionConflictException extends ConflictException {
    public DailyNoteVersionConflictException() {
        super("daily_note.note.version_conflict", "Daily note was updated by another teammate; please reload the latest version");
    }
}
