package com.scrumify.scrumify.domain.exception;

public class DailyCheckinAlreadyCompletedException extends ConflictException {
    public DailyCheckinAlreadyCompletedException() {
        super("daily_checkin.checkin.already_completed", "Daily check-in for today has already been completed");
    }
}
