package com.vyloop.backend.dto;

import com.vyloop.backend.model.GoalStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateGoalStatusRequest {

    @NotNull(message = "Goal status is required")
    private GoalStatus status;

    public GoalStatus getStatus() {
        return status;
    }

    public void setStatus(GoalStatus status) {
        this.status = status;
    }
}