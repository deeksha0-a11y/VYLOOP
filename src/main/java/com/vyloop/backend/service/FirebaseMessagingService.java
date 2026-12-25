package com.vyloop.backend.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

import org.springframework.stereotype.Service;

@Service
public class FirebaseMessagingService {

    public String sendNotification(
            String token,
            String title,
            String body) {

        try {
            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(
                            Notification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .build()
                    )
                    .build();

            return FirebaseMessaging.getInstance()
                    .send(message);

         } catch (Exception exception) {
             throw new IllegalStateException(
                     "Failed to send Firebase notification", exception);
         }
    }
}
