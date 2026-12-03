package com.scrumify.scrumify.application.scrum.command.updatesprintstatus;

import java.util.List;

import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;

public record SprintStatusResult(
        SprintResult sprint,
        List<PbiResult> donePbis,
        List<PbiResult> unfinishedPbis) {
}
