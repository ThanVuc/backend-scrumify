package com.scrumify.scrumify.api.dto.request.comment;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest(
        @NotBlank(message = "Content is required")
        String content) {
}
