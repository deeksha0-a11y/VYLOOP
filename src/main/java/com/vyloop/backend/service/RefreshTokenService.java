package com.vyloop.backend.service;

import com.vyloop.backend.model.RefreshToken;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.RefreshTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    private static final long REFRESH_TOKEN_DAYS = 7;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String createRefreshToken(User user) {

        String rawToken = generateRawToken();

        RefreshToken token = new RefreshToken();
        token.setTokenHash(hashToken(rawToken));
        token.setUser(user);
        token.setExpiresAt(
                LocalDateTime.now().plusDays(REFRESH_TOKEN_DAYS)
        );

        refreshTokenRepository.save(token);

        return rawToken;
    }

    @Transactional
    public RotationResult rotateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid refresh token"
                        )
                );

        if (oldToken.isRevoked()
                || !oldToken.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Refresh token expired or revoked"
            );
        }

        oldToken.setRevoked(true);

        String newRawToken = generateRawToken();

        RefreshToken newToken = new RefreshToken();
        newToken.setTokenHash(hashToken(newRawToken));
        newToken.setUser(oldToken.getUser());
        newToken.setExpiresAt(
                LocalDateTime.now().plusDays(REFRESH_TOKEN_DAYS)
        );

        refreshTokenRepository.save(newToken);

        return new RotationResult(oldToken.getUser(), newRawToken);
    }

    private String generateRawToken() {

        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to hash refresh token", e
            );
        }
    }

    public record RotationResult(
            User user,
            String refreshToken
    ) {}
    @Transactional
public void revokeRefreshToken(String rawToken) {

    String tokenHash = hashToken(rawToken);

    RefreshToken refreshToken = refreshTokenRepository
            .findByTokenHash(tokenHash)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Invalid refresh token"
                    )
            );

    refreshToken.setRevoked(true);
}
}