package com.scrumify.scrumify.api.dto.response.retrospective;

import java.util.UUID;

public record RetrospectiveItemResponse(
        UUID id,
        String category,
        String content) {
}
