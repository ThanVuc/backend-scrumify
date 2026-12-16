package com.scrumify.scrumify.application.dailynews.query.getdailynews;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.application.dailynews.repository.DailyNewsRepository;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class GetDailyNewsQueryHandler {
    private static final int TOP_LIMIT = 5;

    private final CurrentUserService currentUserService;
    private final DailyNewsRepository dailyNewsRepository;

    public GetDailyNewsQueryHandler(
            CurrentUserService currentUserService,
            DailyNewsRepository dailyNewsRepository) {
        this.currentUserService = currentUserService;
        this.dailyNewsRepository = dailyNewsRepository;
    }

    @Transactional(readOnly = true)
    public DailyNewsResult handle() {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID userId = claim.id();
        var overview = dailyNewsRepository.loadOverview(userId);
        var continueWorkingTasks = dailyNewsRepository.findTopContinueWorkingTasks(userId, TOP_LIMIT);
        var recentProjects = dailyNewsRepository.findTopRecentProjects(userId, TOP_LIMIT);

        return new DailyNewsResult(overview, continueWorkingTasks, recentProjects);
    }
}
