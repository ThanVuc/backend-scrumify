package com.scrumify.scrumify.application.guidance.support.rule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.scrumify.scrumify.application.guidance.model.EvaluatedRecommendation;
import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.TaskItem;
import com.scrumify.scrumify.application.guidance.model.RecommendationCode;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

@Component
public class TaskGuidanceRule implements GuidanceRule {

    @Override
    public boolean supports(GuidanceContext context) {
        return context == GuidanceContext.ALL || context == GuidanceContext.TASK;
    }

    @Override
    public List<EvaluatedRecommendation> evaluate(GuidanceSnapshot snapshot, UUID entityId) {
        List<EvaluatedRecommendation> items = new ArrayList<>();
        Map<UUID, BigDecimal> loggedHoursByTaskId = snapshot.loggedHoursByTaskId();

        for (TaskItem task : snapshot.tasks()) {
            if (entityId != null && !task.id().equals(entityId)) {
                continue;
            }

            if (task.status() != TaskStatus.DONE && !task.assigned()) {
                items.add(EvaluatedRecommendation.from(
                        RecommendationCode.TASK_MISSING_ASSIGNEE,
                        task.id(),
                        task.code(),
                        task.title()));
            }

            if (task.status() != TaskStatus.DONE && task.estimatedTimeHour() == null) {
                items.add(EvaluatedRecommendation.from(
                        RecommendationCode.TASK_MISSING_ESTIMATE,
                        task.id(),
                        task.code(),
                        task.title()));
            }

            if (task.estimatedTimeHour() != null) {
                BigDecimal loggedHours = loggedHoursByTaskId.getOrDefault(task.id(), BigDecimal.ZERO);
                if (loggedHours.compareTo(task.estimatedTimeHour()) > 0) {
                    items.add(EvaluatedRecommendation.from(
                            RecommendationCode.TASK_HOURS_EXCEED_ESTIMATE,
                            task.id(),
                            task.code(),
                            task.title()));
                }
            }
        }

        return items;
    }
}
