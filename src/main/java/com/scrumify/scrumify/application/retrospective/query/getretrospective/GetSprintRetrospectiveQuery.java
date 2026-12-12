package com.scrumify.scrumify.application.retrospective.query.getretrospective;

import java.util.UUID;

public record GetSprintRetrospectiveQuery(
        UUID projectId,
        UUID sprintId) {
}
