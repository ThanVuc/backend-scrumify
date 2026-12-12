package com.scrumify.scrumify.application.scrum.repository;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.PbiLink;

public interface PbiLinkRepository {
    List<PbiLink> findByPbiIdOrderByCreatedAtDesc(UUID pbiId);

    List<PbiLink> findBySourcePbiId(UUID sourcePbiId);

    List<PbiLink> saveAll(List<PbiLink> links);

    void deleteAll(List<PbiLink> links);
}
