
package com.vyloop.backend.dto;

import com.vyloop.backend.model.RecurrenceType;
import com.vyloop.backend.model.AlarmDuration;
import com.vyloop.backend.model.AlarmSound;
import java.time.LocalDateTime;

public class ReminderResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime reminderTime;
    private boolean completed;
    private LocalDateTime createdAt;
    private RecurrenceType recurrenceType;
    private AlarmSound alarmSound;
    private AlarmDuration alarmDuration;

    public ReminderResponse(
            Long id,
            String title,
            String description,
            LocalDateTime reminderTime,
            boolean completed,
            LocalDateTime createdAt,
            RecurrenceType recurrenceType,
            AlarmSound alarmSound,
            AlarmDuration alarmDuration) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.reminderTime = reminderTime;
        this.completed = completed;
        this.createdAt = createdAt;
        this.recurrenceType = recurrenceType;
        this.alarmSound = alarmSound;
        this.alarmDuration = alarmDuration;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public RecurrenceType getRecurrenceType() {
        return recurrenceType;
    }

    public AlarmSound getAlarmSound() {
        return alarmSound;
    }

    public AlarmDuration getAlarmDuration() {
        return alarmDuration;
    }
}
