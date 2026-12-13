package com.scrumify.scrumify.application.dailynote.command.upsertdailynote;

import java.time.Instant;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailynote.model.DailyNoteResult;
import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.exception.DailyNoteForbiddenException;
import com.scrumify.scrumify.domain.exception.DailyNoteVersionConflictException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpsertDailyNoteCommandHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final ProjectDailyNoteRepository dailyNoteRepository;

    public UpsertDailyNoteCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            ProjectDailyNoteRepository dailyNoteRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.dailyNoteRepository = dailyNoteRepository;
    }

    @Transactional
    public DailyNoteResult handle(UpsertDailyNoteCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID projectId = command.projectId();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new DailyNoteForbiddenException();
        }

        var existingOpt = dailyNoteRepository.findByProjectIdAndNoteDate(projectId, command.noteDate());
        if (existingOpt.isEmpty()) {
            if (command.version() != 0L) {
                throw new DailyNoteVersionConflictException();
            }

            var note = new ProjectDailyNote();
            note.setProject(project);
            note.setNoteDate(command.noteDate());
            note.setWhatWeDid(command.whatWeDid());
            note.setWhatsNext(command.whatsNext());
            note.setVersion(1L);

            try {
                return DailyNoteResult.from(dailyNoteRepository.saveAndFlush(note));
            } catch (DataIntegrityViolationException ex) {
                throw new DailyNoteVersionConflictException();
            }
        }

        ProjectDailyNote existing = existingOpt.get();
        if (existing.getVersion() != command.version()) {
            throw new DailyNoteVersionConflictException();
        }

        Instant now = Instant.now();
        int updatedRows = dailyNoteRepository.updateWithVersion(
                existing.getId(),
                command.version(),
                command.whatWeDid(),
                command.whatsNext(),
                now);
        if (updatedRows == 0) {
            throw new DailyNoteVersionConflictException();
        }

        return new DailyNoteResult(
                existing.getId(),
                projectId,
                command.noteDate(),
                command.whatWeDid(),
                command.whatsNext(),
                command.version() + 1L,
                existing.getCreatedAt(),
                now);
    }
}
