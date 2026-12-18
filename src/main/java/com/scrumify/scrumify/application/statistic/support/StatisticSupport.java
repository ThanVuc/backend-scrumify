package com.scrumify.scrumify.application.statistic.support;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.StatisticForbiddenException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

public final class StatisticSupport {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private StatisticSupport() {
    }

    public static UUID requireProjectMember(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            MemberRepository memberRepository,
            UUID projectId) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }
        projectRepository.findById(projectId)
                .orElseThrow(ProjectNotFoundException::new);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, claim.id())) {
            throw new StatisticForbiddenException();
        }
        return claim.id();
    }

    public static BigDecimal percentage(int numerator, int denominator) {
        if (denominator <= 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(numerator)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(denominator), 1, RoundingMode.HALF_UP);
    }

    public static BigDecimal scale1(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(1, RoundingMode.HALF_UP);
    }

    public static BigDecimal scale2(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
