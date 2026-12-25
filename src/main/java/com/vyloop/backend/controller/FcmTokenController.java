
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.RegisterFcmTokenRequest;
import com.vyloop.backend.service.DeliveryOutboxService;
import com.vyloop.backend.service.FcmTokenService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/fcm")
public class FcmTokenController {

    private final FcmTokenService fcmTokenService;
    private final DeliveryOutboxService deliveryOutboxService;

    public FcmTokenController(
            FcmTokenService fcmTokenService,
            DeliveryOutboxService deliveryOutboxService) {
        this.fcmTokenService = fcmTokenService;
        this.deliveryOutboxService = deliveryOutboxService;
    }

    @PostMapping("/register-token")
    public ResponseEntity<String> registerToken(
            Authentication authentication,
            @Valid @RequestBody RegisterFcmTokenRequest request) {

        fcmTokenService.registerToken(authentication.getName(), request);

        return ResponseEntity.ok("FCM token registered successfully");
    }

    @PostMapping("/test")
    public ResponseEntity<String> sendTestNotification(
            Authentication authentication) {

        deliveryOutboxService.queuePush(
                authentication.getName(),
                "VYLOOP Test Notification",
                "Your VYLOOP push notifications are working.");
        return ResponseEntity.accepted()
                .body("Test notification queued for delivery");
    }
}
