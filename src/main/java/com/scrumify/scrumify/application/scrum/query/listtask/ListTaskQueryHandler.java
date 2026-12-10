package com.scrumify.scrumify.application.scrum.query.listtask;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListTaskQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final PbiRepository pbiRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final WorklogRepository worklogRepository;

    public ListTaskQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            PbiRepository pbiRepository,
            SprintRepository sprintRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.pbiRepository = pbiRepository;
        this.sprintRepository = sprintRepository;
        this.taskRepository = taskRepository;
        this.worklogRepository = worklogRepository;
    }

    @Transactional(readOnly = true)
    public TaskListResult handle(ListTaskQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        if (query.pbiId() != null) {
            var pbi = pbiRepository.findActiveById(query.pbiId())
                    .orElseThrow(PbiNotFoundException::new);
            if (!pbi.getBacklog().getProject().getId().equals(query.projectId())) {
                throw new PbiNotFoundException();
            }
        }

        if (query.sprintId() != null) {
            sprintRepository.findByIdAndProjectId(query.sprintId(), query.projectId())
                    .orElseThrow(SprintNotFoundException::new);
        }

        TaskSort effectiveSort = query.sort() != null
                ? query.sort()
                : TaskSort.fromParam(null, query.sprintId());

        PageSlice<Task> slice = taskRepository.findActiveForUser(
                claim.id(),
                query.projectId(),
                query.pbiId(),
                query.isDebt(),
                query.workType(),
                query.status(),
                query.priority(),
                query.assigneeId(),
                query.sprintId(),
                query.search(),
                effectiveSort,
                query.page(),
                query.size(),
                query.pageIgnore());

        Map<UUID, BigDecimal> loggedHoursByTaskId = slice.items().isEmpty()
                ? Map.of()
                : worklogRepository.sumTimeHoursByTaskIdIn(slice.items().stream().map(Task::getId).toList());

        List<TaskItemResult> items = slice.items().stream()
                .map(task -> TaskItemResult.from(task, loggedHoursByTaskId.getOrDefault(task.getId(), BigDecimal.ZERO)))
                .toList();
        return new TaskListResult(items, slice.pagination());
    }
}
