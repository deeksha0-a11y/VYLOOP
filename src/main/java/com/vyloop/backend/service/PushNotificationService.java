
package com.vyloop.backend.service;

import com.vyloop.backend.dto.SendNotificationRequest;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationService {

    private final DeliveryOutboxService deliveryOutboxService;

    public PushNotificationService(
            DeliveryOutboxService deliveryOutboxService) {
        this.deliveryOutboxService = deliveryOutboxService;
    }

    public void sendToUser(
            String email,
            SendNotificationRequest request) {

        deliveryOutboxService.queuePush(
                email, request.getTitle(), request.getBody());
    }
}
