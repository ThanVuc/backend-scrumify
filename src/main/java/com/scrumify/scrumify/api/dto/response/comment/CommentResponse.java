package com.scrumify.scrumify.api.dto.response.comment;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID pbiId,
        UUID taskId,
        UserSummary user,
        String content,
        Instant createdAt,
        Instant updatedAt) {

    public record UserSummary(UUID id, String name) {
    }
}
