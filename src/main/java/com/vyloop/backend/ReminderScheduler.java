
package com.vyloop.backend;

import com.vyloop.backend.model.Reminder;
import com.vyloop.backend.model.Notification;
import com.vyloop.backend.repository.ReminderRepository;
import com.vyloop.backend.repository.NotificationRepository;
import com.vyloop.backend.service.DeliveryOutboxService;

import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReminderScheduler {

    private final ReminderRepository reminderRepository;
    private final NotificationRepository notificationRepository;
    private final DeliveryOutboxService deliveryOutboxService;

    public ReminderScheduler(
            ReminderRepository reminderRepository,
            NotificationRepository notificationRepository,
            DeliveryOutboxService deliveryOutboxService) {

        this.reminderRepository = reminderRepository;
        this.notificationRepository = notificationRepository;
        this.deliveryOutboxService = deliveryOutboxService;
    }

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void checkDueReminders() {

        List<Reminder> dueReminders =
                reminderRepository.findDueReminders(
                        LocalDateTime.now(), PageRequest.of(0, 50));

        for (Reminder reminder : dueReminders) {

            String title = "Reminder: " + reminder.getTitle();

            String message = reminder.getDescription() == null
                    || reminder.getDescription().isBlank()
                    ? "Your scheduled reminder is due."
                    : reminder.getDescription();

            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setUser(reminder.getUser());
            notificationRepository.save(notification);

            deliveryOutboxService.queuePush(
                    reminder.getUser().getEmail(), title, message);

            reminder.setTriggered(true);
            reminderRepository.save(reminder);
        }
    }
}
