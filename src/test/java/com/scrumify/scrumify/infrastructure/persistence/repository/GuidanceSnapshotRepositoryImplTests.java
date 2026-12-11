package com.scrumify.scrumify.infrastructure.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.PbiProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.SprintProjection;

class GuidanceSnapshotRepositoryImplTests {

    private JpaGuidanceSnapshotRepository jpaRepository;
    private GuidanceSnapshotRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(JpaGuidanceSnapshotRepository.class);
        repository = new GuidanceSnapshotRepositoryImpl(jpaRepository);
    }

    @Test
    void loadSnapshot_pbiContextLoadsOnlyPbiData() {
        UUID projectId = UUID.randomUUID();
        UUID pbiId = UUID.randomUUID();
        PbiProjection projection = mock(PbiProjection.class);
        when(projection.getId()).thenReturn(pbiId);
        when(projection.getCode()).thenReturn("SCRUM-1");
        when(projection.getTitle()).thenReturn("Title");
        when(projection.getStatus()).thenReturn(PbiStatus.TODO);
        when(jpaRepository.findActivePbiByIdAndProjectId(pbiId, projectId)).thenReturn(Optional.of(projection));
        when(jpaRepository.existsActiveTaskByPbiId(pbiId)).thenReturn(true);

        GuidanceSnapshot snapshot = repository.loadSnapshot(projectId, GuidanceContext.PBI, pbiId);

        assertThat(snapshot.targetValid()).isTrue();
        assertThat(snapshot.pbis()).hasSize(1);
        assertThat(snapshot.pbiIdsWithActiveTasks()).containsExactly(pbiId);
        verify(jpaRepository, never()).findActiveTasksInActiveSprintByProjectId(any());
        verify(jpaRepository, never()).sumTimeHoursByTaskIdIn(any());
        verify(jpaRepository, never()).findSprintsByProjectIdAndStatusIn(any(), any());
    }

    @Test
    void loadSnapshot_sprintContextSkipsTasksAndWorklogs() {
        UUID projectId = UUID.randomUUID();
        UUID sprintId = UUID.randomUUID();
        SprintProjection sprint = mock(SprintProjection.class);
        when(sprint.getId()).thenReturn(sprintId);
        when(sprint.getCode()).thenReturn("SPR-1");
        when(sprint.getName()).thenReturn("Sprint 1");
        when(sprint.getStatus()).thenReturn(SprintStatus.ACTIVE);
        when(jpaRepository.findSprintByIdAndProjectId(sprintId, projectId)).thenReturn(Optional.of(sprint));
        when(jpaRepository.findActivePbisBySprintId(sprintId)).thenReturn(List.of());

        GuidanceSnapshot snapshot = repository.loadSnapshot(projectId, GuidanceContext.SPRINT, sprintId);

        assertThat(snapshot.targetValid()).isTrue();
        assertThat(snapshot.sprints()).hasSize(1);
        verify(jpaRepository, never()).findActiveTasksInActiveSprintByProjectId(any());
        verify(jpaRepository, never()).sumTimeHoursByTaskIdIn(any());
        verify(jpaRepository, never()).findPbiIdsWithActiveTasksByProjectId(any());
    }

    @Test
    void loadSnapshot_allContextSkipsWorklogsWhenNoTasksAndValidatesTarget() {
        UUID projectId = UUID.randomUUID();
        UUID missingEntityId = UUID.randomUUID();

        when(jpaRepository.findSprintsByProjectIdAndStatusIn(any(), any())).thenReturn(List.of());
        when(jpaRepository.findActivePbisByProjectId(projectId)).thenReturn(List.of());
        when(jpaRepository.findPbiIdsWithActiveTasksByProjectId(projectId)).thenReturn(Set.of());
        when(jpaRepository.findActiveTasksInActiveSprintByProjectId(projectId)).thenReturn(List.of());
        when(jpaRepository.existsActiveTaskByIdAndProjectId(missingEntityId, projectId)).thenReturn(false);
        when(jpaRepository.existsSprintByIdAndProjectId(missingEntityId, projectId)).thenReturn(false);

        GuidanceSnapshot snapshot = repository.loadSnapshot(projectId, GuidanceContext.ALL, missingEntityId);

        assertThat(snapshot.targetValid()).isFalse();
        verify(jpaRepository, never()).sumTimeHoursByTaskIdIn(any());
    }
}
