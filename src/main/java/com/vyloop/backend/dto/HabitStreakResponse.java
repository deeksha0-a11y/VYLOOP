package com.vyloop.backend.dto;

import com.vyloop.backend.model.HabitFrequency;
import java.time.LocalDate;

public class HabitStreakResponse {

    private Long habitId;
    private int currentStreak;
    private HabitFrequency frequency;
    private LocalDate lastCompletedDate;

    public HabitStreakResponse(Long habitId, int currentStreak,
                               HabitFrequency frequency,
                               LocalDate lastCompletedDate) {
        this.habitId = habitId;
        this.currentStreak = currentStreak;
        this.frequency = frequency;
        this.lastCompletedDate = lastCompletedDate;
    }

    public Long getHabitId() {
        return habitId;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public HabitFrequency getFrequency() {
        return frequency;
    }

    public LocalDate getLastCompletedDate() {
        return lastCompletedDate;
    }
}