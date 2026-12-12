package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.domain.entity.member.Member;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaMemberRepository;

@Repository
public class MemberRepositoryImpl implements MemberRepository {
    private final JpaMemberRepository jpaMemberRepository;

    public MemberRepositoryImpl(JpaMemberRepository jpaMemberRepository) {
        this.jpaMemberRepository = jpaMemberRepository;
    }

    @Override
    public Member save(Member member) {
        return jpaMemberRepository.save(member);
    }

    @Override
    public List<Member> saveAll(List<Member> members) {
        return jpaMemberRepository.saveAll(members);
    }

    @Override
    public List<Member> findByProjectId(UUID projectId) {
        return jpaMemberRepository.findByProjectIdOrderByJoinedAtAsc(projectId);
    }

    @Override
    public Set<UUID> findUserIdsByProjectIdAndUserIdIn(UUID projectId, Collection<UUID> userIds) {
        return jpaMemberRepository.findUserIdsByProjectIdAndUserIdIn(projectId, userIds);
    }

    @Override
    public boolean existsByProjectIdAndUserId(UUID projectId, UUID userId) {
        return jpaMemberRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    @Override
    public Optional<Member> findByProjectIdAndUserId(UUID projectId, UUID userId) {
        return jpaMemberRepository.findByProjectIdAndUserId(projectId, userId);
    }

    @Override
    public long countByProjectId(UUID projectId) {
        return jpaMemberRepository.countByProjectId(projectId);
    }
}
