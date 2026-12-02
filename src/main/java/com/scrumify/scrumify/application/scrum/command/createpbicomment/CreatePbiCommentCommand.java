package com.scrumify.scrumify.application.scrum.command.createpbicomment;

import java.util.UUID;

public record CreatePbiCommentCommand(
        UUID pbiId,
        String content) {
}
