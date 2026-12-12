package com.scrumify.scrumify.application.retrospective.model;

import java.util.UUID;

public record RetrospectiveItemResult(
        UUID id,
        String category,
        String content) {
}
