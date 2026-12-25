package com.vyloop.backend.dto;

import com.vyloop.backend.model.GoalStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class GoalResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDate targetDate;
    private GoalStatus status;
    private LocalDateTime createdAt;

    public GoalResponse(Long id, String title, String description,
                        LocalDate targetDate, GoalStatus status,
                        LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.targetDate = targetDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getTargetDate() { return targetDate; }
    public GoalStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}