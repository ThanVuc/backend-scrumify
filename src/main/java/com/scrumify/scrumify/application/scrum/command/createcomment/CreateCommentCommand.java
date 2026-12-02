package com.scrumify.scrumify.application.scrum.command.createcomment;

import java.util.UUID;

public record CreateCommentCommand(
        UUID taskId,
        String content) {
}
