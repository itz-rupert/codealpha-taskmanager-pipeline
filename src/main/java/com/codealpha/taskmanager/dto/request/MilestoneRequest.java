package com.codealpha.taskmanager.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MilestoneRequest(

    @NotBlank(message = "title cannot be blank")
    @Size(max = 150, message = "title cannot exceed 150 characters")
    String title

) {
}
