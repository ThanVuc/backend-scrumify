package com.scrumify.scrumify.application.scrum.query.listpbicomment;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class ListPbiCommentQueryHandler {
    private final CurrentUserService currentUserService;
    private final PbiRepository pbiRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;

    public ListPbiCommentQueryHandler(
            CurrentUserService currentUserService,
            PbiRepository pbiRepository,
            MemberRepository memberRepository,
            CommentRepository commentRepository) {
        this.currentUserService = currentUserService;
        this.pbiRepository = pbiRepository;
        this.memberRepository = memberRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentResult> handle(UUID pbiId) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var pbi = pbiRepository.findActiveById(pbiId)
                .orElseThrow(PbiNotFoundException::new);

        var projectId = pbi.getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new PbiNotFoundException();
        }

        return commentRepository.findByPbiIdOrderByCreatedAtAsc(pbi.getId()).stream()
                .map(CommentResult::from)
                .toList();
    }
}
