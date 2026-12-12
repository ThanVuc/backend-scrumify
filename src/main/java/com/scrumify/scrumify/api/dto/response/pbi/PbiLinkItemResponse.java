package com.scrumify.scrumify.api.dto.response.pbi;

import java.time.Instant;
import java.util.UUID;

public record PbiLinkItemResponse(
        UUID id,
        String direction,
        LinkedPbiSummary pbi,
        Instant createdAt) {

    public record LinkedPbiSummary(
            UUID id,
            String code,
            String title,
            String status,
            boolean isLocked) {
    }
}
