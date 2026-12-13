package com.scrumify.scrumify.application.dailynote.query.getdailynote;

import java.time.LocalDate;
import java.util.UUID;

public record GetDailyNoteQuery(
        UUID projectId,
        LocalDate noteDate) {
}
