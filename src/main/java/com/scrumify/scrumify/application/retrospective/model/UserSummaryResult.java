package com.scrumify.scrumify.application.retrospective.model;

import java.util.UUID;

public record UserSummaryResult(
        UUID id,
        String name) {
}
