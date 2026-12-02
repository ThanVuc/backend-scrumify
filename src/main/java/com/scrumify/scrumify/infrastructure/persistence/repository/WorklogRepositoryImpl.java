package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaWorklogRepository;

@Repository
public class WorklogRepositoryImpl implements WorklogRepository {
    private final JpaWorklogRepository jpaWorklogRepository;

    public WorklogRepositoryImpl(JpaWorklogRepository jpaWorklogRepository) {
        this.jpaWorklogRepository = jpaWorklogRepository;
    }

    @Override
    public Worklog save(Worklog worklog) {
        return jpaWorklogRepository.save(worklog);
    }

    @Override
    public Optional<Worklog> findById(UUID worklogId) {
        return jpaWorklogRepository.findByIdWithTaskAndProject(worklogId);
    }

    @Override
    public List<Worklog> findByTaskIdOrderByCreatedAtDesc(UUID taskId) {
        return jpaWorklogRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
    }

    @Override
    public void delete(Worklog worklog) {
        jpaWorklogRepository.delete(worklog);
    }
}
