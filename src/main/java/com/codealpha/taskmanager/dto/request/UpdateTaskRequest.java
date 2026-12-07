package com.codealpha.taskmanager.dto.request;

import com.codealpha.taskmanager.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 150, message = "title must be at most 150 characters")
        String title,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        TaskStatus status
) {
}
