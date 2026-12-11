package com.scrumify.scrumify.api.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Pattern;

public class GuidanceQueryRequest {

    @Pattern(regexp = "^(ALL|PBI|TASK|SPRINT)$", message = "Scope must be ALL, PBI, TASK, or SPRINT")
    private String scope = "ALL";

    private UUID entityId;

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = (scope == null || scope.isBlank()) ? "ALL" : scope;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
}
