package com.scrumify.scrumify.application.scrum.query.detailpbi;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiLink;

public record PbiLinkItemResult(
        UUID id,
        String direction,
        LinkedPbiSummaryResult pbi,
        Instant createdAt) {

    public record LinkedPbiSummaryResult(
            UUID id,
            String code,
            String title,
            String status,
            boolean isLocked) {
    }

    public static PbiLinkItemResult from(PbiLink link, UUID currentPbiId) {
        boolean outgoing = link.getSourcePbi().getId().equals(currentPbiId);
        Pbi linkedPbi = outgoing ? link.getTargetPbi() : link.getSourcePbi();
        return new PbiLinkItemResult(
                link.getId(),
                outgoing ? "OUTGOING" : "INCOMING",
                new LinkedPbiSummaryResult(
                        linkedPbi.getId(),
                        linkedPbi.getCode(),
                        linkedPbi.getTitle(),
                        linkedPbi.getStatus().name(),
                        linkedPbi.isLocked()),
                link.getCreatedAt());
    }
}
