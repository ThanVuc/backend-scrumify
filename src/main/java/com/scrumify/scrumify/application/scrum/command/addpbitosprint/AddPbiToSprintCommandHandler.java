package com.scrumify.scrumify.application.scrum.command.addpbitosprint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintPbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.sprint.SprintPbi;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintCompletedException;
import com.scrumify.scrumify.domain.exception.SprintIdMismatchException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class AddPbiToSprintCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final PbiRepository pbiRepository;
    private final SprintPbiRepository sprintPbiRepository;

    public AddPbiToSprintCommandHandler(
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

    @Transactional
    public AddPbiToSprintResult handle(AddPbiToSprintCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        if (command.bodySprintId() != null && !command.bodySprintId().equals(command.sprintId())) {
            throw new SprintIdMismatchException();
        }

        projectRepository.findDetailByIdAndUserId(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var sprint = sprintRepository.findByIdAndProjectId(command.sprintId(), command.projectId())
                .orElseThrow(SprintNotFoundException::new);

        if (sprint.getStatus() == SprintStatus.COMPLETED) {
            throw new SprintCompletedException();
        }

        Set<UUID> uniqueIds = new LinkedHashSet<>(command.pbis());
        List<Pbi> foundPbis = pbiRepository.findActiveByIdInAndProjectId(uniqueIds, command.projectId());
        if (foundPbis.size() != uniqueIds.size()) {
            throw new PbiNotFoundException();
        }

        for (Pbi pbi : foundPbis) {
            if (pbi.isLocked()) {
                throw new PbiLockedException();
            }
        }

        for (Pbi pbi : foundPbis) {
            pbi.setSprint(sprint);
            pbi.touchUpdatedAt();
        }
        pbiRepository.saveAll(foundPbis);

        Instant now = Instant.now();
        for (Pbi pbi : foundPbis) {
            if (pbi.isLocked()) {
                throw new PbiLockedException();
            }
        }

        for (Pbi pbi : foundPbis) {
            if (!sprintPbiRepository.existsBySprintIdAndPbiId(sprint.getId(), pbi.getId())) {
                SprintPbi sprintPbi = new SprintPbi();
                sprintPbi.setSprint(sprint);
                sprintPbi.setPbi(pbi);
                sprintPbiRepository.save(sprintPbi);
            }
        }

        return new AddPbiToSprintResult(sprint.getId(), new ArrayList<>(uniqueIds), now);
    }
}
