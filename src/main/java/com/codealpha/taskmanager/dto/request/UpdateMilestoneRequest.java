
package com.codealpha.taskmanager.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateMilestoneRequest(
        @NotNull(message = "completed must be provided")
        Boolean completed
) {}
