package com.scrumify.scrumify.api.dto.request.checklist;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateChecklistRequest {

    @Size(max = 256, message = "Name must not exceed 256 characters")
    private String name;
    private boolean namePresent;

    private Boolean isDone;
    private boolean isDonePresent;

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    @JsonSetter("isDone")
    public void setIsDone(Boolean isDone) {
        this.isDone = isDone;
        this.isDonePresent = true;
    }

    @AssertTrue(message = "Name must not be blank")
    public boolean isNameValid() {
        return !namePresent || (name != null && !name.isBlank());
    }

    @AssertTrue(message = "isDone must not be null")
    public boolean isDoneValid() {
        return !isDonePresent || isDone != null;
    }
}
