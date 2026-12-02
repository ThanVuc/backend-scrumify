package com.scrumify.scrumify.application.scrum.query.detailtask;

import java.util.List;

import com.scrumify.scrumify.application.scrum.command.createchecklist.ChecklistResult;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;

public record TaskDetailResult(
        TaskItemResult task,
        List<ChecklistResult> checklists,
        List<WorklogResult> worklogs,
        List<CommentResult> comments) {
}
