package com.scrumify.scrumify.application.retrospective.query.listactionitems;

import java.util.UUID;

public record ListActionItemsQuery(
        UUID projectId,
        String status) {
}
