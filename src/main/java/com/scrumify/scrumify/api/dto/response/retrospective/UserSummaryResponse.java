package com.scrumify.scrumify.api.dto.response.retrospective;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String name) {
}
