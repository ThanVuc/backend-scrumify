package com.scrumify.scrumify.application.scrum.query.detailtask;

import java.util.UUID;

public record DetailTaskQuery(UUID projectId, UUID taskId) {
}
