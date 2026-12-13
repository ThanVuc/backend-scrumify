package com.scrumify.scrumify.application.retrospective.command.submitreflection;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveSubmission;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.exception.RetrospectiveAlreadySubmittedException;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class SubmitReflectionCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final UserRepository userRepository;
    private final SprintRetrospectiveRepository retrospectiveRepository;
    private final RetrospectiveSubmissionRepository submissionRepository;
    private final RetrospectiveItemRepository itemRepository;

    public SubmitReflectionCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            UserRepository userRepository,
            SprintRetrospectiveRepository retrospectiveRepository,
            RetrospectiveSubmissionRepository submissionRepository,
            RetrospectiveItemRepository itemRepository) {
        this.accessGuard = accessGuard;
        this.userRepository = userRepository;
        this.retrospectiveRepository = retrospectiveRepository;
        this.submissionRepository = submissionRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public SubmitReflectionResult handle(SubmitReflectionCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectMember(command.projectId(), userId);
        Sprint sprint = accessGuard.requireSprintInProject(command.sprintId(), command.projectId());

        if (sprint.getStatus() == SprintStatus.PLANNED) {
            throw new RetrospectiveInvalidStateException(
                    "Reflections can only be submitted for ACTIVE or COMPLETED Sprints");
        }

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(sprint.getId())
                .orElseGet(() -> {
                    var created = new SprintRetrospective();
                    created.setProject(sprint.getProject());
                    created.setSprint(sprint);
                    return retrospectiveRepository.save(created);
                });

        if (retro.getStatus() != RetrospectiveStatus.COLLECTING) {
            throw new RetrospectiveInvalidStateException("Retrospective is already completed");
        }

        if (submissionRepository.existsByRetrospectiveIdAndUserId(retro.getId(), userId)) {
            throw new RetrospectiveAlreadySubmittedException();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        var submission = new RetrospectiveSubmission();
        submission.setRetrospective(retro);
        submission.setUser(user);
        submission.setSubmittedAt(Instant.now());
        var savedSubmission = submissionRepository.save(submission);

        List<RetrospectiveItem> items = new ArrayList<>();
        for (String content : command.wentWell()) {
            var item = new RetrospectiveItem();
            item.setRetrospective(retro);
            item.setCategory(RetrospectiveItemCategory.WENT_WELL);
            item.setContent(content.trim());
            items.add(item);
        }
        for (String content : command.needsImprovement()) {
            var item = new RetrospectiveItem();
            item.setRetrospective(retro);
            item.setCategory(RetrospectiveItemCategory.NEEDS_IMPROVEMENT);
            item.setContent(content.trim());
            items.add(item);
        }
        itemRepository.saveAll(items);

        SubmissionProgressResult progress = accessGuard.buildSubmissionProgress(
                command.projectId(), retro.getId());

        return new SubmitReflectionResult(
                retro.getId(),
                retro.getStatus().name(),
                progress,
                savedSubmission.getSubmittedAt());
    }
}
