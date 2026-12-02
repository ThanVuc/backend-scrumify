package com.scrumify.scrumify.application.scrum.command.updatecomment;

import java.util.UUID;

public record UpdateCommentCommand(
        UUID commentId,
        String content) {
}
