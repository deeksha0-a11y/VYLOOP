
package com.vyloop.backend.service;

import com.vyloop.backend.dto.NotificationResponse;
import com.vyloop.backend.model.Notification;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {

        this.notificationRepository = notificationRepository;
    }

    public Page<NotificationResponse> getMyNotifications(
            String email, Pageable pageable) {

        return notificationRepository
                .findAllByUserEmailOrderByCreatedAtDesc(email, pageable)
                .map(this::convertToResponse);
    }

    public long getUnreadCount(String email) {

        return notificationRepository
                .countByUserEmailAndReadFalse(email);
    }

    @Transactional
    public void markAsRead(Long id, String email) {

        Notification notification = notificationRepository
                .findById(id)
                .filter(n -> n.getUser().getEmail().equals(email))
                .orElseThrow(() ->
                        new IllegalArgumentException("Notification not found"));

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void createPostNotification(
            User recipient,
            User actor,
            String type,
            Long postId,
            String message) {

        if (recipient.getId().equals(actor.getId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setActor(actor);
        notification.setType(type);
        notification.setPostId(postId);
        notification.setTitle("POST_ACTIVITY");
        notification.setMessage(message);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    @Transactional
    public void createTaskNotification(
            User user,
            String type,
            String title,
            String message) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    private NotificationResponse convertToResponse(
            Notification notification) {

        User actor = notification.getActor();

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getType(),
                notification.getPostId(),
                actor == null ? null : actor.getName()
        );
    }
}
