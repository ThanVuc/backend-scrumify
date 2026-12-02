package com.scrumify.scrumify.application.scrum.query.listepic;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.epic.Epic;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListEpicQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final EpicRepository epicRepository;
    private final PbiRepository pbiRepository;

    public ListEpicQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            EpicRepository epicRepository,
            PbiRepository pbiRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.epicRepository = epicRepository;
        this.pbiRepository = pbiRepository;
    }

    @Transactional(readOnly = true)
    public EpicListResult handle(ListEpicQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        List<Epic> epics = epicRepository.findActiveByProjectId(query.projectId(), query.search());
        if (epics.isEmpty()) {
            return new EpicListResult(
                    List.of(),
                    new EpicListResult.EpicStatisticResult(0, 0, 0));
        }

        List<UUID> epicIds = epics.stream().map(Epic::getId).toList();
        List<Pbi> activePbis = pbiRepository.findActiveByEpicIdIn(epicIds);
        Map<UUID, List<Pbi>> pbisByEpicId = activePbis.stream()
                .collect(Collectors.groupingBy(pbi -> pbi.getEpic().getId()));

        List<EpicListResult.EpicListItemResult> items = epics.stream()
                .map(epic -> {
                    List<Pbi> epicPbis = pbisByEpicId.getOrDefault(epic.getId(), List.of());
                    int completionCount = (int) epicPbis.stream()
                            .filter(p -> p.getStatus() == PbiStatus.DONE)
                            .count();
                    int inProgressCount = (int) epicPbis.stream()
                            .filter(p -> p.getStatus() == PbiStatus.INPROGRESS)
                            .count();
                    int completionPercentage = epicPbis.isEmpty()
                            ? 0
                            : (int) Math.round(completionCount * 100.0 / epicPbis.size());
                    EpicResult.UserSummaryResult createdBy = epic.getCreatedBy() == null
                            ? null
                            : new EpicResult.UserSummaryResult(
                                    epic.getCreatedBy().getId(),
                                    epic.getCreatedBy().getFullName());
                    return new EpicListResult.EpicListItemResult(
                            epic.getId(),
                            query.projectId(),
                            epic.getCode(),
                            epic.getName(),
                            epic.getDescription(),
                            new EpicListResult.EpicItemStatisticResult(
                                    completionCount, inProgressCount, completionPercentage),
                            createdBy,
                            epic.getCreatedAt(),
                            epic.getUpdatedAt(),
                            epic.getArchivedAt());
                })
                .toList();

        int totalEpics = epics.size();
        int totalPbis = activePbis.size();
        int totalDone = (int) activePbis.stream()
                .filter(p -> p.getStatus() == PbiStatus.DONE)
                .count();
        int overallCompletion = totalPbis == 0 ? 0 : (int) Math.round(totalDone * 100.0 / totalPbis);

        return new EpicListResult(
                items,
                new EpicListResult.EpicStatisticResult(totalEpics, totalPbis, overallCompletion));
    }
}
