package com.scrumify.scrumify.api.mapper;

import java.util.List;

import com.scrumify.scrumify.api.dto.request.dailycheckin.CompleteDailyCheckinRequest;
import com.scrumify.scrumify.api.dto.response.dailycheckin.DailyCheckinResponse;
import com.scrumify.scrumify.api.dto.response.dailycheckin.DailyCheckinTodayResponse;
import com.scrumify.scrumify.application.scrum.command.completedailycheckin.CompleteDailyCheckinCommand;
import com.scrumify.scrumify.application.scrum.command.completedailycheckin.DailyCheckinResult;
import com.scrumify.scrumify.application.scrum.query.gettodaydailycheckin.DailyCheckinTodayResult;
import com.scrumify.scrumify.domain.entity.dailycheckin.NoWorklogReason;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public final class DailyCheckinMapper {
    private DailyCheckinMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CompleteDailyCheckinCommand toCompleteCommand(CompleteDailyCheckinRequest request) {
        if (request == null) {
            return new CompleteDailyCheckinCommand(List.of(), null, null);
        }
        List<CompleteDailyCheckinCommand.TaskUpdateItem> items = request.taskUpdates() == null
                ? List.of()
                : request.taskUpdates().stream()
                        .map(item -> new CompleteDailyCheckinCommand.TaskUpdateItem(
                                item.taskId(),
                                item.status() == null ? null : TaskStatus.valueOf(item.status()),
                                item.timeHours(),
                                item.logDate(),
                                item.description()))
                        .toList();
        NoWorklogReason reason = request.noWorklogReason() == null
                ? null
                : NoWorklogReason.valueOf(request.noWorklogReason());
        return new CompleteDailyCheckinCommand(items, reason, request.customReason());
    }

    public static DailyCheckinResponse toResponse(DailyCheckinResult result) {
        if (result == null) {
            return null;
        }
        return new DailyCheckinResponse(
                result.id(),
                result.userId(),
                result.checkinDate(),
                result.targetDate(),
                result.status(),
                result.noWorklogReason(),
                result.customReason(),
                result.completedAt(),
                result.createdAt(),
                result.updatedAt());
    }

    public static DailyCheckinTodayResponse toTodayResponse(DailyCheckinTodayResult result) {
        var summary = new DailyCheckinTodayResponse.Summary(
                result.summary().assignedTasksCount(),
                result.summary().loggedTasksCount(),
                result.summary().totalLoggedHours());
        var tasks = result.assignedTasks().stream()
                .map(t -> new DailyCheckinTodayResponse.TaskItem(
                        t.id(),
                        t.projectId(),
                        t.code(),
                        t.title(),
                        t.status(),
                        t.loggedHours(),
                        t.hasWorklog()))
                .toList();
        return new DailyCheckinTodayResponse(
                result.required(),
                result.checkinDate(),
                result.targetDate(),
                result.scenario(),
                summary,
                tasks,
                toResponse(result.checkin()));
    }
}
