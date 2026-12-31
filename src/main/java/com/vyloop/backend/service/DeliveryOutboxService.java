
package com.vyloop.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vyloop.backend.model.DeliveryOutbox;
import com.vyloop.backend.repository.DeliveryOutboxRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;

@Service
public class DeliveryOutboxService {

    private static final Logger logger =
            LoggerFactory.getLogger(DeliveryOutboxService.class);

    private static final int NONCE_LENGTH = 12;
    private static final int TAG_BITS = 128;

    private final DeliveryOutboxRepository repository;
    private final ObjectMapper objectMapper;
    private final SecretKeySpec encryptionKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public DeliveryOutboxService(
            DeliveryOutboxRepository repository,
            ObjectMapper objectMapper,
            @Value("${jwt.secret}") String jwtSecret) {
        this.repository = repository;
        this.objectMapper = objectMapper;

        try {
            byte[] key = MessageDigest.getInstance("SHA-256")
                    .digest(("vyloop-outbox:" + jwtSecret)
                            .getBytes(StandardCharsets.UTF_8));
            this.encryptionKey = new SecretKeySpec(key, "AES");
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to initialize outbox encryption", exception);
        }
    }

    @Transactional
    public void queueVerificationEmail(
            String email, String name, String link) {
        queue("EMAIL_VERIFICATION", new EmailPayload(email, name, link));
    }

    @Transactional
    public void queuePasswordResetEmail(
            String email, String name, String link) {
        queue("EMAIL_PASSWORD_RESET", new EmailPayload(email, name, link));
    }

    @Transactional
    public void queuePush(String email, String title, String body) {
        queue("PUSH", new PushPayload(email, title, body));
    }

    private void queue(String channel, Object payload) {
        try {
            byte[] plainText = objectMapper.writeValueAsBytes(payload);
            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey,
                    new GCMParameterSpec(TAG_BITS, nonce));
            byte[] encrypted = cipher.doFinal(plainText);
            byte[] envelope = new byte[nonce.length + encrypted.length];
            System.arraycopy(nonce, 0, envelope, 0, nonce.length);
            System.arraycopy(encrypted, 0, envelope, nonce.length,
                    encrypted.length);

            DeliveryOutbox record = new DeliveryOutbox();
            record.setChannel(channel);
            record.setEncryptedPayload(Base64.getEncoder()
                    .encodeToString(envelope));
            record.setAvailableAt(LocalDateTime.now());
            repository.save(record);
        } catch (Exception exception) {
            logger.error("Failed to queue {} notification delivery",
                    channel, exception);

            throw new IllegalStateException(
                    "Unable to queue notification delivery", exception);
        }
    }

    byte[] decrypt(String encryptedPayload) throws Exception {
        byte[] envelope = Base64.getDecoder().decode(encryptedPayload);
        if (envelope.length <= NONCE_LENGTH) {
            throw new IllegalArgumentException(
                    "Invalid encrypted outbox payload");
        }

        byte[] nonce = Arrays.copyOfRange(envelope, 0, NONCE_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(
                envelope, NONCE_LENGTH, envelope.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, encryptionKey,
                new GCMParameterSpec(TAG_BITS, nonce));
        return cipher.doFinal(ciphertext);
    }

    public record EmailPayload(String email, String name, String link) {
    }

    public record PushPayload(String email, String title, String body) {
    }
}
