package com.scrumify.scrumify.application.dailynews.command.recordprojectvisit;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailynews.model.ProjectVisitResult;
import com.scrumify.scrumify.application.dailynews.repository.DailyNewsRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.exception.DailyNewsForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class RecordProjectVisitCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final DailyNewsRepository dailyNewsRepository;

    public RecordProjectVisitCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            DailyNewsRepository dailyNewsRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.dailyNewsRepository = dailyNewsRepository;
    }

    @Transactional
    public ProjectVisitResult handle(RecordProjectVisitCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID userId = claim.id();
        UUID projectId = command.projectId();

        projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new DailyNewsForbiddenException();
        }

        Instant lastVisitedAt = dailyNewsRepository.upsertProjectVisit(userId, projectId, Instant.now());
        return new ProjectVisitResult(projectId, userId, lastVisitedAt);
    }
}
