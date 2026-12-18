package com.scrumify.scrumify.application.scrum.command.updatepbi;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiLinkRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintPbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiLink;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintPbi;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.exception.EpicNotFoundException;
import com.scrumify.scrumify.domain.exception.FieldValidationException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintCompletedException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdatePbiCommandHandler {
    private final CurrentUserService currentUserService;
    private final PbiRepository pbiRepository;
    private final ProjectRepository projectRepository;
    private final EpicRepository epicRepository;
    private final SprintRepository sprintRepository;
    private final SprintPbiRepository sprintPbiRepository;
    private final PbiLinkRepository pbiLinkRepository;
    private final UserRepository userRepository;

    public UpdatePbiCommandHandler(
            CurrentUserService currentUserService,
            PbiRepository pbiRepository,
            ProjectRepository projectRepository,
            EpicRepository epicRepository,
            SprintRepository sprintRepository,
            SprintPbiRepository sprintPbiRepository,
            PbiLinkRepository pbiLinkRepository,
            UserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.pbiRepository = pbiRepository;
        this.projectRepository = projectRepository;
        this.epicRepository = epicRepository;
        this.sprintRepository = sprintRepository;
        this.sprintPbiRepository = sprintPbiRepository;
        this.pbiLinkRepository = pbiLinkRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PbiResult handle(UpdatePbiCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var pbi = pbiRepository.findById(command.pbiId())
                .orElseThrow(PbiNotFoundException::new);

        var projectId = pbi.getBacklog().getProject().getId();
        projectRepository.findDetailByIdAndUserId(projectId, claim.id())
                .orElseThrow(PbiNotFoundException::new);

        if (pbi.isLocked()) {
            throw new PbiLockedException();
        }

        if (Boolean.TRUE.equals(command.archived())) {
            if (pbi.getArchivedAt() == null) {
                pbi.setArchivedAt(Instant.now());
                pbi.touchUpdatedAt();
                pbi = pbiRepository.save(pbi);
            }
            return PbiResult.from(pbi, pbi.getSprint());
        }

        if (pbi.getArchivedAt() != null) {
            throw new PbiNotFoundException();
        }

        if (command.epicIdPresent()) {
            if (command.epicId() == null) {
                pbi.setEpic(null);
            } else {
                var epic = epicRepository.findActiveByIdAndProjectId(command.epicId(), projectId)
                        .orElseThrow(EpicNotFoundException::new);
                pbi.setEpic(epic);
            }
        }

        if (command.sprintIdPresent()) {
            if (command.sprintId() == null) {
                pbi.setSprint(null);
            } else {
                var targetSprint = sprintRepository.findByIdAndProjectId(command.sprintId(), projectId)
                        .orElseThrow(SprintNotFoundException::new);
                if (targetSprint.getStatus() == SprintStatus.COMPLETED) {
                    throw new SprintCompletedException();
                }

                pbi.setSprint(targetSprint);
                if (!sprintPbiRepository.existsBySprintIdAndPbiId(targetSprint.getId(), pbi.getId())) {
                    var sprintPbi = new SprintPbi();
                    sprintPbi.setSprint(targetSprint);
                    sprintPbi.setPbi(pbi);
                    sprintPbiRepository.save(sprintPbi);
                }
            }
        }

        if (command.linkedPbiIdsPresent()) {
            replaceOutgoingLinks(pbi, projectId, claim.id(), command.linkedPbiIds());
        }

        if (command.titlePresent()) {
            pbi.setTitle(command.title().trim());
        }
        if (command.descriptionPresent()) {
            pbi.setDescription(command.description());
        }
        if (command.priorityPresent()) {
            pbi.setPriority(command.priority());
        }
        if (command.storyPointsPresent()) {
            pbi.setStoryPoints(command.storyPoints());
        }
        if (command.statusPresent()) {
            if (command.status() == PbiStatus.DONE) {
                if (pbi.getStatus() != PbiStatus.DONE || pbi.getCompletedAt() == null) {
                    pbi.setCompletedAt(Instant.now());
                }
            } else {
                pbi.setCompletedAt(null);
            }
            pbi.setStatus(command.status());
        }
        if (Boolean.TRUE.equals(command.moveToTop())) {
            pbi.setMoveToTopAt(Instant.now());
        }

        pbi.touchUpdatedAt();
        var savedPbi = pbiRepository.save(pbi);
        return PbiResult.from(savedPbi, savedPbi.getSprint());
    }

    private void replaceOutgoingLinks(
            Pbi sourcePbi,
            UUID projectId,
            UUID currentUserId,
            List<UUID> requestedTargetIds) {
        Set<UUID> uniqueTargetIds = requestedTargetIds == null
                ? Set.of()
                : new LinkedHashSet<>(requestedTargetIds);

        if (uniqueTargetIds.contains(sourcePbi.getId())) {
            throw new FieldValidationException("linkedPbiIds", "PBI cannot be linked to itself");
        }

        Map<UUID, Pbi> targetsById = Map.of();
        if (!uniqueTargetIds.isEmpty()) {
            List<Pbi> foundTargets = pbiRepository.findActiveByIdInAndProjectId(uniqueTargetIds, projectId);
            if (foundTargets.size() != uniqueTargetIds.size()) {
                throw new PbiNotFoundException();
            }
            targetsById = foundTargets.stream()
                    .collect(Collectors.toMap(Pbi::getId, p -> p));
        }

        List<PbiLink> existingLinks = pbiLinkRepository.findBySourcePbiId(sourcePbi.getId());
        List<PbiLink> toDelete = existingLinks.stream()
                .filter(link -> !uniqueTargetIds.contains(link.getTargetPbi().getId()))
                .toList();
        if (!toDelete.isEmpty()) {
            pbiLinkRepository.deleteAll(toDelete);
        }

        Set<UUID> alreadyLinkedIds = existingLinks.stream()
                .map(link -> link.getTargetPbi().getId())
                .collect(Collectors.toSet());

        List<UUID> idsToAdd = uniqueTargetIds.stream()
                .filter(id -> !alreadyLinkedIds.contains(id))
                .toList();

        if (!idsToAdd.isEmpty()) {
            User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(UserNotFoundException::new);
            List<PbiLink> newLinks = new java.util.ArrayList<>();
            for (UUID targetId : idsToAdd) {
                PbiLink link = new PbiLink();
                link.setSourcePbi(sourcePbi);
                link.setTargetPbi(targetsById.get(targetId));
                link.setCreatedBy(currentUser);
                newLinks.add(link);
            }
            pbiLinkRepository.saveAll(newLinks);
        }
    }
}
