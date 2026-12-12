package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.PbiLinkRepository;
import com.scrumify.scrumify.domain.entity.pbi.PbiLink;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaPbiLinkRepository;

@Repository
public class PbiLinkRepositoryImpl implements PbiLinkRepository {
    private final JpaPbiLinkRepository jpaRepository;

    public PbiLinkRepositoryImpl(JpaPbiLinkRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<PbiLink> findByPbiIdOrderByCreatedAtDesc(UUID pbiId) {
        return jpaRepository.findByPbiIdOrderByCreatedAtDesc(pbiId);
    }

    @Override
    public List<PbiLink> findBySourcePbiId(UUID sourcePbiId) {
        return jpaRepository.findBySourcePbiId(sourcePbiId);
    }

    @Override
    public List<PbiLink> saveAll(List<PbiLink> links) {
        return jpaRepository.saveAll(links);
    }

    @Override
    public void deleteAll(List<PbiLink> links) {
        jpaRepository.deleteAll(links);
    }
}
