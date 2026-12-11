package com.scrumify.scrumify.application.scrum.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public interface PbiRepository {
    long countActiveByProjectId(UUID projectId);
    long countTotalByProjectId(UUID projectId);
    long countBacklogByProjectId(UUID projectId);
    long countDebtByProjectId(UUID projectId);
    Pbi save(Pbi pbi);
    List<Pbi> saveAll(List<Pbi> pbis);
    Optional<Pbi> findById(UUID pbiId);
    Optional<Pbi> findActiveById(UUID pbiId);
    PageSlice<Pbi> findActiveByBacklogId(
            UUID backlogId,
            PbiStatus status,
            UUID epicId,
            boolean unassignedEpic,
            String search,
            int page,
            int size,
            boolean pageIgnore);
    List<Pbi> findActiveByEpicId(UUID epicId);
    List<Pbi> findActiveByEpicIdIn(Collection<UUID> epicIds);
    List<Pbi> findActiveByIdInAndProjectId(Collection<UUID> pbiIds, UUID projectId);
    List<Pbi> findActiveBySprintId(UUID sprintId);
    List<Pbi> findActiveBySprintIdIn(Collection<UUID> sprintIds);
    List<Pbi> findActiveByProjectIdWithSprint(UUID projectId);
}
