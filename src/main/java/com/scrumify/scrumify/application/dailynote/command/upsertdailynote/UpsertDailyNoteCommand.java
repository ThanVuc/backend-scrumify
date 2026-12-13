package com.scrumify.scrumify.application.dailynote.command.upsertdailynote;

import java.time.LocalDate;
import java.util.UUID;

public record UpsertDailyNoteCommand(
        UUID projectId,
        LocalDate noteDate,
        String whatWeDid,
        String whatsNext,
        long version) {
}
