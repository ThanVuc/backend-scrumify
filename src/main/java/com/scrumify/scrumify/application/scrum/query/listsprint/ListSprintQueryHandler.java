package com.scrumify.scrumify.application.scrum.query.listsprint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintPbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintPbi;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListSprintQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final PbiRepository pbiRepository;
    private final SprintPbiRepository sprintPbiRepository;

    public ListSprintQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            PbiRepository pbiRepository,
            SprintPbiRepository sprintPbiRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.pbiRepository = pbiRepository;
        this.sprintPbiRepository = sprintPbiRepository;
    }

    @Transactional(readOnly = true)
    public SprintListResult handle(ListSprintQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(query.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        List<Sprint> sprints = sprintRepository.findByProjectIdWithFilters(
                query.projectId(), query.pbiId(), query.epicId(), query.search());
        if (sprints.isEmpty()) {
            return new SprintListResult(
                    List.of(),
                    new SprintListResult.SprintStatisticResult(0, 0.0, 0, 0.0));
        }

        List<UUID> sprintIds = sprints.stream().map(Sprint::getId).toList();
        Map<UUID, List<Pbi>> activePbisBySprintId = pbiRepository.findActiveBySprintIdIn(sprintIds).stream()
                .collect(Collectors.groupingBy(pbi -> pbi.getSprint().getId()));

        List<UUID> completedSprintIds = sprints.stream()
                .filter(s -> s.getStatus() == SprintStatus.COMPLETED)
                .map(Sprint::getId)
                .toList();
        Map<UUID, List<SprintPbi>> historyBySprintId = completedSprintIds.isEmpty()
                ? Map.of()
                : sprintPbiRepository.findBySprintIdInWithActivePbis(completedSprintIds).stream()
                        .collect(Collectors.groupingBy(sp -> sp.getSprint().getId()));

        List<SprintListResult.SprintListItemResult> items = new ArrayList<>(sprints.size());
        int activeVelocity = 0;
        int completedPbisCount = 0;
        int completedSprintCount = 0;
        int completedResolvedSpSum = 0;
        int totalSpCommitmentSum = 0;

        for (Sprint sprint : sprints) {
            List<Pbi> currentPbis = activePbisBySprintId.getOrDefault(sprint.getId(), List.of());
            int pbisCount;
            int spCount;
            int resolvedSp;
            int doneCountForSprint;

            if (sprint.getStatus() == SprintStatus.COMPLETED) {
                Map<UUID, Pbi> distinctPbis = new LinkedHashMap<>();
                for (SprintPbi sp : historyBySprintId.getOrDefault(sprint.getId(), List.of())) {
                    distinctPbis.put(sp.getPbi().getId(), sp.getPbi());
                }
                for (Pbi pbi : currentPbis) {
                    distinctPbis.put(pbi.getId(), pbi);
                }

                pbisCount = distinctPbis.size();
                spCount = distinctPbis.values().stream()
                        .mapToInt(p -> p.getStoryPoints() == null ? 0 : p.getStoryPoints())
                        .sum();
                List<Pbi> resolvedInSprint = distinctPbis.values().stream()
                        .filter(p -> p.getStatus() == PbiStatus.DONE
                                && p.getSprint() != null
                                && sprint.getId().equals(p.getSprint().getId()))
                        .toList();
                resolvedSp = resolvedInSprint.stream()
                        .mapToInt(p -> p.getStoryPoints() == null ? 0 : p.getStoryPoints())
                        .sum();
                doneCountForSprint = resolvedInSprint.size();

                completedSprintCount++;
                completedResolvedSpSum += resolvedSp;
            } else {
                pbisCount = currentPbis.size();
                spCount = currentPbis.stream()
                        .mapToInt(p -> p.getStoryPoints() == null ? 0 : p.getStoryPoints())
                        .sum();
                List<Pbi> donePbis = currentPbis.stream()
                        .filter(p -> p.getStatus() == PbiStatus.DONE)
                        .toList();
                resolvedSp = donePbis.stream()
                        .mapToInt(p -> p.getStoryPoints() == null ? 0 : p.getStoryPoints())
                        .sum();
                doneCountForSprint = donePbis.size();

                if (sprint.getStatus() == SprintStatus.ACTIVE) {
                    activeVelocity = resolvedSp;
                }
            }

            completedPbisCount += doneCountForSprint;
            totalSpCommitmentSum += spCount;
            items.add(new SprintListResult.SprintListItemResult(
                    SprintResult.from(sprint), pbisCount, spCount, resolvedSp));
        }

        double pace = completedSprintCount == 0
                ? 0.0
                : Math.round((completedResolvedSpSum * 10.0) / completedSprintCount) / 10.0;
        double avgCommitment = Math.round((totalSpCommitmentSum * 10.0) / sprints.size()) / 10.0;

        return new SprintListResult(
                items,
                new SprintListResult.SprintStatisticResult(
                        activeVelocity, pace, completedPbisCount, avgCommitment));
    }
}
