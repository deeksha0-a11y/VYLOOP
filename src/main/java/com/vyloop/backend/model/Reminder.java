
package com.vyloop.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private LocalDateTime reminderTime;

    @Column(nullable = false)
    private boolean completed = false;

    @Column(nullable = false)
    private boolean triggered = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecurrenceType recurrenceType = RecurrenceType.NONE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlarmSound alarmSound = AlarmSound.CLASSIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AlarmDuration alarmDuration = AlarmDuration.THIRTY_SECONDS;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() {
        return id;
    }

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

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }

    public RecurrenceType getRecurrenceType() {
        return recurrenceType;
    }

    public void setRecurrenceType(RecurrenceType recurrenceType) {
        this.recurrenceType = recurrenceType == null
                ? RecurrenceType.NONE
                : recurrenceType;
    }

    public AlarmSound getAlarmSound() {
        return alarmSound;
    }

    public void setAlarmSound(AlarmSound alarmSound) {
        this.alarmSound = alarmSound == null
                ? AlarmSound.CLASSIC
                : alarmSound;
    }

    public AlarmDuration getAlarmDuration() {
        return alarmDuration;
    }

    public void setAlarmDuration(AlarmDuration alarmDuration) {
        this.alarmDuration = alarmDuration == null
                ? AlarmDuration.THIRTY_SECONDS
                : alarmDuration;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
