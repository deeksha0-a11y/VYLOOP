package com.vyloop.backend.dto;

import com.vyloop.backend.model.HabitFrequency;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class HabitResponse {

    private Long id;
    private String title;
    private String description;
    private HabitFrequency frequency;
    private LocalDate startDate;
    private LocalDateTime createdAt;

    public HabitResponse(Long id, String title, String description,
                         HabitFrequency frequency, LocalDate startDate,
                         LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.frequency = frequency;
        this.startDate = startDate;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public HabitFrequency getFrequency() { return frequency; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}