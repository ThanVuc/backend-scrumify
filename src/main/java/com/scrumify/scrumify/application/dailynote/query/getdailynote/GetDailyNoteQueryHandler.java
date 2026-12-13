package com.scrumify.scrumify.application.dailynote.query.getdailynote;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailynote.model.DailyNoteResult;
import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.exception.DailyNoteForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class GetDailyNoteQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final ProjectDailyNoteRepository dailyNoteRepository;

    public GetDailyNoteQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            ProjectDailyNoteRepository dailyNoteRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.dailyNoteRepository = dailyNoteRepository;
    }

    @Transactional(readOnly = true)
    public DailyNoteResult handle(GetDailyNoteQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID projectId = query.projectId();
        projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new DailyNoteForbiddenException();
        }

        return dailyNoteRepository.findByProjectIdAndNoteDate(projectId, query.noteDate())
                .map(DailyNoteResult::from)
                .orElseGet(() -> DailyNoteResult.empty(projectId, query.noteDate()));
    }
}
