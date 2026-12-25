
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.NotificationResponse;
import com.vyloop.backend.dto.PageResponse;
import com.vyloop.backend.service.NotificationService;

import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.vyloop.backend.util.PageRequests;


@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageResponse<NotificationResponse> getMyNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return PageResponse.from(notificationService.getMyNotifications(
                authentication.getName(),
                PageRequests.of(page, size,
                        Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(Authentication authentication) {

        return notificationService.getUnreadCount(
                authentication.getName());
    }

    @PatchMapping("/{id}/read")
    public void markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        notificationService.markAsRead(
                id, authentication.getName());
    }
}

