package com.scrumify.scrumify.application.scrum.query.listepic;

import java.util.UUID;

public record ListEpicQuery(UUID projectId, String search) {
}
