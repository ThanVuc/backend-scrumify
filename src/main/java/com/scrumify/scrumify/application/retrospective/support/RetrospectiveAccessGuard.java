package com.scrumify.scrumify.application.retrospective.support;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.member.Member;
import com.scrumify.scrumify.domain.entity.member.MemberRole;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.RetrospectiveForbiddenException;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Component
public class RetrospectiveAccessGuard {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final SprintRepository sprintRepository;
    private final RetrospectiveSubmissionRepository submissionRepository;

    public RetrospectiveAccessGuard(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            SprintRepository sprintRepository,
            RetrospectiveSubmissionRepository submissionRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.sprintRepository = sprintRepository;
        this.submissionRepository = submissionRepository;
    }

    public UUID requireCurrentUserId() {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }
        return claim.id();
    }

    public Member requireProjectMember(UUID projectId, UUID userId) {
        projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        return memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(RetrospectiveForbiddenException::new);
    }

    public Member requireProjectOwner(UUID projectId, UUID userId) {
        Member member = requireProjectMember(projectId, userId);
        if (member.getRole() != MemberRole.OWNER) {
            throw new RetrospectiveForbiddenException(
                    "Only the Project Manager can perform this retrospective action");
        }
        return member;
    }

    public Sprint requireSprintInProject(UUID sprintId, UUID projectId) {
        return sprintRepository.findByIdAndProjectId(sprintId, projectId)
                .orElseThrow(SprintNotFoundException::new);
    }

    public SubmissionProgressResult buildSubmissionProgress(UUID projectId, UUID retrospectiveId) {
        int totalMembersCount = (int) memberRepository.countByProjectId(projectId);
        int submittedCount = (int) submissionRepository.countByRetrospectiveId(retrospectiveId);
        boolean allSubmitted = submittedCount >= totalMembersCount;
        return new SubmissionProgressResult(submittedCount, totalMembersCount, allSubmitted);
    }

    public void requireWizardReady(UUID projectId, SprintRetrospective retrospective) {
        if (retrospective.getStatus() != RetrospectiveStatus.COLLECTING) {
            throw new RetrospectiveInvalidStateException("Retrospective is already completed");
        }
        SubmissionProgressResult progress = buildSubmissionProgress(projectId, retrospective.getId());
        if (!progress.allSubmitted()) {
            throw new RetrospectiveInvalidStateException(
                    "All project members must submit their reflection before managing the retrospective");
        }
    }
}
