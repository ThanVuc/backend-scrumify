package com.scrumify.scrumify.application.guidance.query.getguidance;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.guidance.mapper.GuidanceMapper;
import com.scrumify.scrumify.application.guidance.support.DetectGuidanceEvaluator;
import com.scrumify.scrumify.application.guidance.support.StarterProgressEvaluator;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.domain.exception.ProjectForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class GetGuidanceQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final StarterProgressEvaluator starterProgressEvaluator;
    private final DetectGuidanceEvaluator detectGuidanceEvaluator;
    private final GuidanceMapper guidanceMapper;

    public GetGuidanceQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            StarterProgressEvaluator starterProgressEvaluator,
            DetectGuidanceEvaluator detectGuidanceEvaluator,
            GuidanceMapper guidanceMapper) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.starterProgressEvaluator = starterProgressEvaluator;
        this.detectGuidanceEvaluator = detectGuidanceEvaluator;
        this.guidanceMapper = guidanceMapper;
    }

    @Transactional(readOnly = true)
    public GetGuidanceQueryResult handle(GetGuidanceQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID projectId = query.projectId();
        projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        projectRepository.findDetailByIdAndUserId(projectId, claim.id())
                .orElseThrow(ProjectForbiddenException::new);

        GuidanceContext context = query.context() != null ? query.context() : GuidanceContext.ALL;
        var starterEvaluation = starterProgressEvaluator.evaluate(projectId, claim.id());
        var detectEvaluation = detectGuidanceEvaluator.evaluate(projectId, context, query.entityId());

        return guidanceMapper.toResult(starterEvaluation, detectEvaluation);
    }
}
