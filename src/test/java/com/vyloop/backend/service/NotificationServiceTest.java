package com.vyloop.backend.service;

import com.vyloop.backend.model.Notification;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationServiceTest {

    @Test
    void savesUnreadTaskCreationNotification() {
        NotificationRepository repository =
                mock(NotificationRepository.class);
        NotificationService service =
                new NotificationService(repository);
        User user = mock(User.class);

        service.createTaskNotification(
                user,
                "GOAL_CREATED",
                "Goal created",
                "Your goal \"Read daily\" was added.");

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());

        Notification notification = captor.getValue();
        assertEquals(user, notification.getUser());
        assertEquals("GOAL_CREATED", notification.getType());
        assertEquals("Goal created", notification.getTitle());
        assertEquals(
                "Your goal \"Read daily\" was added.",
                notification.getMessage());
        assertFalse(notification.isRead());
    }
}
