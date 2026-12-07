package com.codealpha.taskmanager.dto.response;

public record MilestoneResponse(
    Long id,
    String title,
    boolean completed
) {
}
