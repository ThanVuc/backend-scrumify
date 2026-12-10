package com.scrumify.scrumify.api.dto.request.task;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateTaskRequest {

    @Size(max = 256, message = "Title must not exceed 256 characters")
    private String title;
    private boolean titlePresent;

    private String description;
    private boolean descriptionPresent;

    private String status;
    private boolean statusPresent;

    private UUID pbiId;
    private boolean pbiIdPresent;

    private Boolean isDebt;
    private boolean isDebtPresent;

    private String workType;
    private boolean workTypePresent;

    private UUID assigneeId;
    private boolean assigneeIdPresent;

    private LocalDate startDate;
    private boolean startDatePresent;

    private LocalDate dueDate;
    private boolean dueDatePresent;

    private String priority;
    private boolean priorityPresent;

    @DecimalMin(value = "0.00", message = "Estimated time hour must be greater than or equal to 0")
    @Digits(integer = 8, fraction = 2, message = "Estimated time hour must have at most 8 integer digits and 2 fractional digits")
    private BigDecimal estimatedTimeHour;
    private boolean estimatedTimeHourPresent;

    private UUID moveBelowTaskId;
    private boolean moveBelowTaskIdPresent;

    private Boolean archived;

    @JsonSetter("title")
    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    @JsonSetter("status")
    public void setStatus(String status) {
        this.status = status;
        this.statusPresent = true;
    }

    @JsonSetter("pbiId")
    public void setPbiId(UUID pbiId) {
        this.pbiId = pbiId;
        this.pbiIdPresent = true;
    }

    @JsonSetter("isDebt")
    public void setIsDebt(Boolean isDebt) {
        this.isDebt = isDebt;
        this.isDebtPresent = true;
    }

    @JsonSetter("workType")
    public void setWorkType(String workType) {
        this.workType = workType;
        this.workTypePresent = true;
    }

    @JsonSetter("assigneeId")
    public void setAssigneeId(UUID assigneeId) {
        this.assigneeId = assigneeId;
        this.assigneeIdPresent = true;
    }

    @JsonSetter("startDate")
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        this.startDatePresent = true;
    }

    @JsonSetter("dueDate")
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        this.dueDatePresent = true;
    }

    @JsonSetter("priority")
    public void setPriority(String priority) {
        this.priority = priority;
        this.priorityPresent = true;
    }

    @JsonSetter("estimatedTimeHour")
    public void setEstimatedTimeHour(BigDecimal estimatedTimeHour) {
        this.estimatedTimeHour = estimatedTimeHour;
        this.estimatedTimeHourPresent = true;
    }

    @JsonSetter("moveBelowTaskId")
    public void setMoveBelowTaskId(UUID moveBelowTaskId) {
        this.moveBelowTaskId = moveBelowTaskId;
        this.moveBelowTaskIdPresent = true;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    @AssertTrue(message = "Title must not be blank")
    public boolean isTitleValid() {
        return !titlePresent || (title != null && !title.isBlank());
    }

    @AssertTrue(message = "Status must be TODO, INPROGRESS, INREVIEW, or DONE")
    public boolean isStatusValid() {
        return !statusPresent || (status != null && status.matches("^(TODO|INPROGRESS|INREVIEW|DONE)$"));
    }

    @AssertTrue(message = "Priority must be LOW, MEDIUM, HIGH, or HIGHEST")
    public boolean isPriorityValid() {
        return !priorityPresent || (priority != null && priority.matches("^(LOW|MEDIUM|HIGH|HIGHEST)$"));
    }

    @AssertTrue(message = "PBI ID must not be null")
    public boolean isPbiIdValid() {
        return !pbiIdPresent || pbiId != null;
    }

    @AssertTrue(message = "isDebt must not be null")
    public boolean isDebtValid() {
        return !isDebtPresent || isDebt != null;
    }

    @AssertTrue(message = "Work type must be DEVELOPMENT, BUG_FIX, TESTING, DESIGN, RESEARCH, DOCUMENTATION, DEVOPS, or OTHER")
    public boolean isWorkTypeValid() {
        return !workTypePresent
                || (workType != null
                        && workType.matches("^(DEVELOPMENT|BUG_FIX|TESTING|DESIGN|RESEARCH|DOCUMENTATION|DEVOPS|OTHER)$"));
    }
}
