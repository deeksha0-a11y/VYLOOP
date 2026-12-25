
package com.vyloop.backend.service;

import com.vyloop.backend.model.EmailVerificationToken;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.EmailVerificationTokenRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final DeliveryOutboxService deliveryOutboxService;

    @Value("${vyloop.frontend.url}")
    private String frontendUrl;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            EmailVerificationTokenRepository tokenRepository,
            UserRepository userRepository,
            DeliveryOutboxService deliveryOutboxService) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.deliveryOutboxService = deliveryOutboxService;
    }

    @Transactional
    public void sendVerificationEmail(User user) {

        if (user.isEmailVerified()) {
            throw new IllegalStateException(
                    "Email is already verified"
            );
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        tokenRepository.deleteByUserId(user.getId());
        tokenRepository.flush();

        EmailVerificationToken token =
                new EmailVerificationToken();

        token.setTokenHash(tokenHash);
        token.setUser(user);
        token.setExpiresAt(
                LocalDateTime.now().plusMinutes(30)
        );
        token.setUsed(false);

        tokenRepository.save(token);

        String verificationLink =
                frontendUrl + "/verify-email.html?token=" + rawToken;

        deliveryOutboxService.queueVerificationEmail(
                user.getEmail(), user.getName(), verificationLink);
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Verification token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken token =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification link"
                                )
                        );

        if (token.isUsed()) {
            throw new IllegalArgumentException(
                    "Verification link has already been used"
            );
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification link has expired"
            );
        }

        User user = token.getUser();

        user.setEmailVerified(true);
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
                    "Unable to process verification token"
            );
        }
    }
}
 