package com.scrumify.scrumify.api.dto.request.epic;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateEpicRequest {

    @Size(max = 128, message = "Name must not exceed 128 characters")
    private String name;
    private boolean namePresent;

    private String description;
    private boolean descriptionPresent;

    private List<UUID> pbis;
    private boolean pbisPresent;

    private Boolean archived;

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    @JsonSetter("pbis")
    public void setPbis(List<UUID> pbis) {
        this.pbis = pbis;
        this.pbisPresent = true;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    @AssertTrue(message = "Name must not be blank")
    public boolean isNameValid() {
        return !namePresent || (name != null && !name.isBlank());
    }

    @AssertTrue(message = "PBIs list must not contain null items")
    public boolean isPbisValid() {
        return !pbisPresent || pbis == null || pbis.stream().noneMatch(Objects::isNull);
    }
}
