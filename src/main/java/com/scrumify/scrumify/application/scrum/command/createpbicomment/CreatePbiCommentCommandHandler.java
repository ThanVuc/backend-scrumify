package com.scrumify.scrumify.application.scrum.command.createpbicomment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.command.createcomment.CommentResult;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.domain.entity.comment.Comment;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CreatePbiCommentCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final PbiRepository pbiRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;

    public CreatePbiCommentCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            PbiRepository pbiRepository,
            MemberRepository memberRepository,
            CommentRepository commentRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.pbiRepository = pbiRepository;
        this.memberRepository = memberRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public CommentResult handle(CreatePbiCommentCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        var author = userRepository.findById(claim.id())
                .orElseThrow(UserNotFoundException::new);

        var pbi = pbiRepository.findActiveById(command.pbiId())
                .orElseThrow(PbiNotFoundException::new);

        var projectId = pbi.getBacklog().getProject().getId();
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new PbiNotFoundException();
        }
        if (pbi.isLocked()) {
            throw new PbiLockedException();
        }

        var comment = new Comment();
        comment.setUser(author);
        comment.setPbi(pbi);
        comment.setTask(null);
        comment.setContent(command.content().trim());

        return CommentResult.from(commentRepository.save(comment));
    }
}
