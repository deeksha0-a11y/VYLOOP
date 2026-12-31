package com.vyloop.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vyloop.backend.model.DeliveryOutbox;
import com.vyloop.backend.model.FcmToken;
import com.vyloop.backend.repository.DeliveryOutboxRepository;
import com.vyloop.backend.repository.FcmTokenRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DeliveryOutboxDispatcher {

    private static final Logger logger =
            LoggerFactory.getLogger(DeliveryOutboxDispatcher.class);
    private static final int MAX_ATTEMPTS = 10;

    private final DeliveryOutboxRepository repository;
    private final DeliveryOutboxService outboxService;
    private final ObjectMapper objectMapper;
    private final EmailService emailService;
    private final FirebaseMessagingService firebaseMessagingService;
    private final FcmTokenRepository fcmTokenRepository;

    public DeliveryOutboxDispatcher(
            DeliveryOutboxRepository repository,
            DeliveryOutboxService outboxService,
            ObjectMapper objectMapper,
            EmailService emailService,
            FirebaseMessagingService firebaseMessagingService,
            FcmTokenRepository fcmTokenRepository) {
        this.repository = repository;
        this.outboxService = outboxService;
        this.objectMapper = objectMapper;
        this.emailService = emailService;
        this.firebaseMessagingService = firebaseMessagingService;
        this.fcmTokenRepository = fcmTokenRepository;
    }

    @Scheduled(fixedDelayString = "${vyloop.outbox.poll-delay-ms:1000}")
    @Transactional
    public void dispatchReadyDeliveries() {
        List<DeliveryOutbox> ready = repository.findReadyForDelivery(
                LocalDateTime.now(), PageRequest.of(0, 20));

        for (DeliveryOutbox delivery : ready) {
            try {
                dispatch(delivery);
                delivery.setStatus("SENT");
                delivery.setLastError(null);
            } catch (Exception exception) {
                retryLater(delivery, exception);
            }
        }
    }

    private void dispatch(DeliveryOutbox delivery) throws Exception {
        byte[] payload = outboxService.decrypt(
                delivery.getEncryptedPayload());

        switch (delivery.getChannel()) {
            case "EMAIL_VERIFICATION" -> {
                DeliveryOutboxService.EmailPayload email =
                        objectMapper.readValue(
                                payload,
                                DeliveryOutboxService.EmailPayload.class);
                emailService.sendVerificationEmail(
                        email.email(), email.name(), email.link());
            }
            case "EMAIL_PASSWORD_RESET" -> {
                DeliveryOutboxService.EmailPayload email =
                        objectMapper.readValue(
                                payload,
                                DeliveryOutboxService.EmailPayload.class);
                emailService.sendPasswordResetEmail(
                        email.email(), email.name(), email.link());
            }
            case "PUSH" -> {
                DeliveryOutboxService.PushPayload push =
                        objectMapper.readValue(
                                payload,
                                DeliveryOutboxService.PushPayload.class);
                List<FcmToken> tokens =
                        fcmTokenRepository.findAllByUserEmailAndActiveTrue(
                                push.email());
                for (FcmToken token : tokens) {
                    firebaseMessagingService.sendNotification(
                            token.getToken(), push.title(), push.body());
                }
            }
            default -> throw new IllegalArgumentException(
                    "Unknown outbox delivery channel");
        }
    }

    private void retryLater(
            DeliveryOutbox delivery, Exception exception) {
        int attempts = delivery.getAttempts() + 1;
        delivery.setAttempts(attempts);
        delivery.setLastError(exception.getClass().getSimpleName());

        if (attempts >= MAX_ATTEMPTS) {
            delivery.setStatus("FAILED");
            logger.error("Delivery {} exhausted its retry limit ({})",
                    delivery.getId(),
                    exception.getClass().getSimpleName());
            return;
        }

        long backoffSeconds = Math.min(3600, 1L << Math.min(attempts, 12));
        delivery.setAvailableAt(
                LocalDateTime.now().plusSeconds(backoffSeconds));
        logger.warn("Delivery {} failed with {}; retry {} scheduled",
                delivery.getId(),
                exception.getClass().getSimpleName(),
                attempts,
                exception);
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeCompletedDeliveries() {
        repository.deleteCompletedBefore(LocalDateTime.now().minusDays(30));
    }
}
