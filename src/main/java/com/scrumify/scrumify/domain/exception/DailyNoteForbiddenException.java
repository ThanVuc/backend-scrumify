package com.scrumify.scrumify.domain.exception;

public class DailyNoteForbiddenException extends ForbiddenException {
    public DailyNoteForbiddenException() {
        super("daily_note.access.forbidden", "You do not have access to this project's daily notes");
    }
}
