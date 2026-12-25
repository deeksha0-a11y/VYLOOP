
package com.vyloop.backend.dto;

import com.vyloop.backend.model.RecurrenceType;
import com.vyloop.backend.model.AlarmDuration;
import com.vyloop.backend.model.AlarmSound;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class CreateReminderRequest {

    @NotBlank(message = "Reminder title is required")
    @Size(max = 100)
    private String title;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Reminder time is required")
    private LocalDateTime reminderTime;

    private RecurrenceType recurrenceType = RecurrenceType.NONE;

    private AlarmSound alarmSound = AlarmSound.CLASSIC;

    private AlarmDuration alarmDuration = AlarmDuration.THIRTY_SECONDS;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalDateTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public RecurrenceType getRecurrenceType() {
        return recurrenceType;
    }

    public void setRecurrenceType(RecurrenceType recurrenceType) {
        this.recurrenceType = recurrenceType;
    }

    public AlarmSound getAlarmSound() {
        return alarmSound;
    }

    public void setAlarmSound(AlarmSound alarmSound) {
        this.alarmSound = alarmSound;
    }

    public AlarmDuration getAlarmDuration() {
        return alarmDuration;
    }

    public void setAlarmDuration(AlarmDuration alarmDuration) {
        this.alarmDuration = alarmDuration;
    }
}
