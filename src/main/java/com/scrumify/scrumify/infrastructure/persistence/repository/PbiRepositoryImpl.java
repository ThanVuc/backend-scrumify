package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.application.common.model.PaginationResult;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaPbiRepository;

@Repository
public class PbiRepositoryImpl implements PbiRepository {
    private final JpaPbiRepository jpaPbiRepository;

    public PbiRepositoryImpl(JpaPbiRepository jpaPbiRepository) {
        this.jpaPbiRepository = jpaPbiRepository;
    }

    @Override
    public long countActiveByProjectId(UUID projectId) {
        return jpaPbiRepository.countActiveByProjectId(projectId);
    }

    @Override
    public long countTotalByProjectId(UUID projectId) {
        return jpaPbiRepository.countTotalByProjectId(projectId);
    }

    @Override
    public long countBacklogByProjectId(UUID projectId) {
        return jpaPbiRepository.countBacklogByProjectId(projectId);
    }

    @Override
    public long countDebtByProjectId(UUID projectId) {
        return jpaPbiRepository.countDebtByProjectId(projectId);
    }

    @Override
    public Pbi save(Pbi pbi) {
        return jpaPbiRepository.save(pbi);
    }

    @Override
    public List<Pbi> saveAll(List<Pbi> pbis) {
        return jpaPbiRepository.saveAll(pbis);
    }

    @Override
    public Optional<Pbi> findById(UUID pbiId) {
        return jpaPbiRepository.findByIdWithBacklogAndProject(pbiId);
    }

    @Override
    public Optional<Pbi> findActiveById(UUID pbiId) {
        return jpaPbiRepository.findActiveByIdWithBacklogAndProject(pbiId);
    }

    @Override
    public PageSlice<Pbi> findActiveByBacklogId(
            UUID backlogId,
            PbiStatus status,
            UUID epicId,
            boolean unassignedEpic,
            String search,
            int page,
            int size,
            boolean pageIgnore) {
        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%" : "";
        if (pageIgnore) {
            List<Pbi> items = jpaPbiRepository.findActiveByBacklogIdWithFilters(
                    backlogId, status, epicId, unassignedEpic, hasSearch, searchPattern, Pageable.unpaged());
            return new PageSlice<>(items, null);
        }
        long total = jpaPbiRepository.countActiveByBacklogIdWithFilters(
                backlogId, status, epicId, unassignedEpic, hasSearch, searchPattern);
        if (total == 0) {
            return new PageSlice<>(List.of(), PaginationResult.of(page, size, 0));
        }
        List<Pbi> items = jpaPbiRepository.findActiveByBacklogIdWithFilters(
                backlogId, status, epicId, unassignedEpic, hasSearch, searchPattern, PageRequest.of(page - 1, size));
        return new PageSlice<>(items, PaginationResult.of(page, size, total));
    }

    @Override
    public List<Pbi> findActiveByEpicId(UUID epicId) {
        return jpaPbiRepository.findActiveByEpicId(epicId);
    }

    @Override
    public List<Pbi> findActiveByEpicIdIn(Collection<UUID> epicIds) {
        return jpaPbiRepository.findActiveByEpicIdIn(epicIds);
    }

    @Override
    public List<Pbi> findActiveByIdInAndProjectId(Collection<UUID> pbiIds, UUID projectId) {
        return jpaPbiRepository.findActiveByIdInAndProjectId(pbiIds, projectId);
    }

    @Override
    public List<Pbi> findActiveBySprintId(UUID sprintId) {
        return jpaPbiRepository.findActiveBySprintId(sprintId);
    }

    @Override
    public List<Pbi> findActiveBySprintIdIn(Collection<UUID> sprintIds) {
        return jpaPbiRepository.findActiveBySprintIdIn(sprintIds);
    }

    @Override
    public List<Pbi> findActiveByProjectIdWithSprint(UUID projectId) {
        return jpaPbiRepository.findActiveByProjectIdWithSprint(projectId);
    }
}
