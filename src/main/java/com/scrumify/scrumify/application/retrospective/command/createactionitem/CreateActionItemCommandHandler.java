package com.scrumify.scrumify.application.retrospective.command.createactionitem;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;
import com.scrumify.scrumify.domain.exception.RetrospectiveItemNotFoundException;
import com.scrumify.scrumify.domain.exception.RetrospectiveNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreateActionItemCommandHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final SprintRetrospectiveRepository retrospectiveRepository;
    private final RetrospectiveItemRepository itemRepository;
    private final RetrospectiveActionItemRepository actionItemRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    public CreateActionItemCommandHandler(
            RetrospectiveAccessGuard accessGuard,
            SprintRetrospectiveRepository retrospectiveRepository,
            RetrospectiveItemRepository itemRepository,
            RetrospectiveActionItemRepository actionItemRepository,
            MemberRepository memberRepository,
            UserRepository userRepository) {
        this.accessGuard = accessGuard;
        this.retrospectiveRepository = retrospectiveRepository;
        this.itemRepository = itemRepository;
        this.actionItemRepository = actionItemRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ActionItemResult handle(CreateActionItemCommand command) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectOwner(command.projectId(), userId);
        accessGuard.requireSprintInProject(command.sprintId(), command.projectId());

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(command.sprintId())
                .orElseThrow(RetrospectiveNotFoundException::new);
        accessGuard.requireWizardReady(command.projectId(), retro);

        RetrospectiveItem item = itemRepository.findByIdAndRetrospectiveId(command.itemId(), retro.getId())
                .orElseThrow(RetrospectiveItemNotFoundException::new);

        if (item.isDismissed() || item.getCategory() != RetrospectiveItemCategory.NEEDS_IMPROVEMENT) {
            throw new RetrospectiveInvalidStateException(
                    "Action Items can only be added to active NEEDS_IMPROVEMENT reflection items");
        }

        if (!memberRepository.existsByProjectIdAndUserId(command.projectId(), command.assigneeId())) {
            throw new RetrospectiveInvalidStateException("Assignee must be a member of the project");
        }
        User assignee = userRepository.findById(command.assigneeId())
                .orElseThrow(UserNotFoundException::new);

        var actionItem = new RetrospectiveActionItem();
        actionItem.setRetrospective(retro);
        actionItem.setImprovementItem(item);
        actionItem.setTitle(command.title().trim());
        actionItem.setDescription(command.description() == null ? null : command.description().trim());
        actionItem.setAssignee(assignee);
        actionItem.setDueDate(command.dueDate());
        actionItem.setStatus(ActionItemStatus.OPEN);

        return ActionItemResult.from(actionItemRepository.save(actionItem));
    }
}
