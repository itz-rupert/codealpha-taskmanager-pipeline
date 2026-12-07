package com.codealpha.taskmanager.dto.response;

import com.codealpha.taskmanager.TaskStatus;
import java.util.List;

public record TaskResponse(
    Long id,
    String title,
    String description,
    TaskStatus status,
    List<MilestoneResponse> milestones,
    Integer progressPercentage
) {
}
