package com.scrumify.scrumify.application.scrum.command.updateepic;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.exception.EpicNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateEpicCommandHandler {
    private final CurrentUserService currentUserService;
    private final EpicRepository epicRepository;
    private final ProjectRepository projectRepository;
    private final PbiRepository pbiRepository;

    public UpdateEpicCommandHandler(
            CurrentUserService currentUserService,
            EpicRepository epicRepository,
            ProjectRepository projectRepository,
            PbiRepository pbiRepository) {
        this.currentUserService = currentUserService;
        this.epicRepository = epicRepository;
        this.projectRepository = projectRepository;
        this.pbiRepository = pbiRepository;
    }

    @Transactional
    public EpicResult handle(UpdateEpicCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var epic = epicRepository.findById(command.epicId())
                .orElseThrow(EpicNotFoundException::new);

        var projectId = epic.getProject().getId();
        projectRepository.findDetailByIdAndUserId(projectId, claim.id())
                .orElseThrow(EpicNotFoundException::new);

        if (Boolean.TRUE.equals(command.archived())) {
            if (epic.getArchivedAt() == null) {
                epic.setArchivedAt(Instant.now());
                epic.touchUpdatedAt();
                epic = epicRepository.save(epic);
            }
            return EpicResult.from(epic);
        }

        if (epic.getArchivedAt() != null) {
            throw new EpicNotFoundException();
        }

        if (command.namePresent()) {
            epic.setName(command.name().trim());
        }
        if (command.descriptionPresent()) {
            epic.setDescription(command.description());
        }

        if (command.pbisPresent()) {
            List<UUID> pbiIds = command.pbis() == null
                    ? List.of()
                    : command.pbis().stream().distinct().toList();

            List<Pbi> requestedPbis;
            if (pbiIds.isEmpty()) {
                requestedPbis = List.of();
            } else {
                requestedPbis = pbiRepository.findActiveByIdInAndProjectId(pbiIds, projectId);
                if (requestedPbis.size() != pbiIds.size()) {
                    throw new PbiNotFoundException();
                }
            }

            Set<UUID> requestedIdSet = new HashSet<>(pbiIds);
            List<Pbi> currentlyAssigned = pbiRepository.findActiveByEpicId(epic.getId());
            List<Pbi> toSave = new ArrayList<>();

            for (Pbi assigned : currentlyAssigned) {
                if (!requestedIdSet.contains(assigned.getId())) {
                    assigned.setEpic(null);
                    assigned.touchUpdatedAt();
                    toSave.add(assigned);
                }
            }

            for (Pbi requested : requestedPbis) {
                if (requested.getEpic() == null || !epic.getId().equals(requested.getEpic().getId())) {
                    requested.setEpic(epic);
                    requested.touchUpdatedAt();
                    toSave.add(requested);
                }
            }

            if (!toSave.isEmpty()) {
                pbiRepository.saveAll(toSave);
            }
        }

        epic.touchUpdatedAt();
        var saved = epicRepository.save(epic);
        return EpicResult.from(saved);
    }
}
