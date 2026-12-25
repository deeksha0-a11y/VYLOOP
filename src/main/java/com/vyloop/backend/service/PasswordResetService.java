
package com.vyloop.backend.service;

import com.vyloop.backend.model.PasswordResetToken;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.PasswordResetTokenRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final DeliveryOutboxService deliveryOutboxService;
    private final PasswordEncoder passwordEncoder;

    @Value("${vyloop.frontend.url}")
    private String frontendUrl;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            DeliveryOutboxService deliveryOutboxService,
            PasswordEncoder passwordEncoder) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.deliveryOutboxService = deliveryOutboxService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void requestPasswordReset(String email) {

        User user = userRepository.findByEmail(email.trim())
                .orElse(null);

        // Do not reveal whether an email is registered.
        if (user == null) {
            return;
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        tokenRepository.deleteByUserId(user.getId());
        tokenRepository.flush();

        PasswordResetToken token = new PasswordResetToken();
        token.setTokenHash(tokenHash);
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        token.setUsed(false);

        tokenRepository.save(token);

        String resetLink =
                frontendUrl + "/reset-password.html?token=" + rawToken;

        deliveryOutboxService.queuePasswordResetEmail(
                user.getEmail(), user.getName(), resetLink);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Reset token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        PasswordResetToken token =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired reset link"
                                )
                        );

        if (token.isUsed()
                || token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid or expired reset link"
            );
        }

        User user = token.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to process reset token"
            );
        }
    }
}

