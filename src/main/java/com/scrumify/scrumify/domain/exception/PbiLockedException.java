package com.scrumify.scrumify.domain.exception;

public class PbiLockedException extends BusinessValidationException {
    public PbiLockedException() {
        super("scrum.pbi.locked", "PBI is locked and cannot be modified");
    }
}
