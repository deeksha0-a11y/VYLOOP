
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.SendNotificationRequest;
import com.vyloop.backend.service.PushNotificationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
public class PushNotificationController {

    private final PushNotificationService pushNotificationService;

    public PushNotificationController(
            PushNotificationService pushNotificationService) {
        this.pushNotificationService = pushNotificationService;
    }

    @PostMapping("/send-test")
    public ResponseEntity<String> sendTestNotification(
            Authentication authentication,
            @Valid @RequestBody SendNotificationRequest request) {

        pushNotificationService.sendToUser(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Notification queued for delivery");
    }
}
