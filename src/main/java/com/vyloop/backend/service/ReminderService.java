
package com.vyloop.backend.service;

import com.vyloop.backend.dto.CreateReminderRequest;
import com.vyloop.backend.dto.ReminderResponse;
import com.vyloop.backend.model.RecurrenceType;
import com.vyloop.backend.model.Reminder;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.ReminderRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReminderService(
            ReminderRepository reminderRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.reminderRepository = reminderRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReminderResponse createReminder(
            String email, CreateReminderRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Reminder reminder = new Reminder();
        reminder.setTitle(request.getTitle());
        reminder.setDescription(request.getDescription());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setRecurrenceType(request.getRecurrenceType());
        reminder.setAlarmSound(request.getAlarmSound());
        reminder.setAlarmDuration(request.getAlarmDuration());
        reminder.setUser(user);

        Reminder savedReminder = reminderRepository.save(reminder);
        notificationService.createTaskNotification(
                user,
                "REMINDER_CREATED",
                "Reminder created",
                "Your reminder \"" + savedReminder.getTitle()
                        + "\" was added for "
                        + savedReminder.getReminderTime() + ".");

        return convertToResponse(savedReminder);
    }

    public Page<ReminderResponse> getMyReminders(
            String email, Pageable pageable) {
        return reminderRepository
                .findAllByUserEmailOrderByReminderTimeAsc(email, pageable)
                .map(this::convertToResponse);
    }

    public ReminderResponse getReminder(Long id, String email) {
        Reminder reminder = reminderRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reminder not found"));

        return convertToResponse(reminder);
    }

    @Transactional
    public ReminderResponse updateReminder(
            Long id, String email, CreateReminderRequest request) {

        Reminder reminder = reminderRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reminder not found"));

        reminder.setTitle(request.getTitle());
        reminder.setDescription(request.getDescription());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setRecurrenceType(request.getRecurrenceType());
        reminder.setAlarmSound(request.getAlarmSound());
        reminder.setAlarmDuration(request.getAlarmDuration());

        // Preserve completion when editing an existing reminder.
        // Reset notification triggering for the updated schedule.
        reminder.setTriggered(false);

        return convertToResponse(reminderRepository.save(reminder));
    }

    @Transactional
    public void deleteReminder(Long id, String email) {
        Reminder reminder = reminderRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reminder not found"));

        reminderRepository.delete(reminder);
    }

    @Transactional
    public ReminderResponse markCompleted(Long id, String email) {
        Reminder reminder = reminderRepository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reminder not found"));

        if (!reminder.isCompleted()) {
            User user = reminder.getUser();

            userRepository.addPoints(user.getId(), 1);

            if (reminder.getRecurrenceType() != null
                    && reminder.getRecurrenceType() != RecurrenceType.NONE) {

                LocalDateTime nextTime = getNextOccurrence(
                        reminder.getReminderTime(),
                        reminder.getRecurrenceType());

                reminder.setReminderTime(nextTime);
                reminder.setTriggered(false);
                reminder.setCompleted(false);

            } else {
                reminder.setCompleted(true);
            }

            reminderRepository.save(reminder);
        }

        return convertToResponse(reminder);
    }

    private LocalDateTime getNextOccurrence(
            LocalDateTime current,
            RecurrenceType recurrenceType) {

        return switch (recurrenceType) {
            case DAILY -> current.plusDays(1);
            case WEEKLY -> current.plusWeeks(1);
            case MONTHLY -> current.plusMonths(1);
            case NONE -> current;
        };
    }

    private ReminderResponse convertToResponse(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getReminderTime(),
                reminder.isCompleted(),
                reminder.getCreatedAt(),
                reminder.getRecurrenceType(),
                reminder.getAlarmSound(),
                reminder.getAlarmDuration()
        );
    }
}
