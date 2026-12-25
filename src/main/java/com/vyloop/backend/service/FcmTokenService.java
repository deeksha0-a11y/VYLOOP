package com.vyloop.backend.service;

import com.vyloop.backend.dto.RegisterFcmTokenRequest;
import com.vyloop.backend.model.FcmToken;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.FcmTokenRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FcmTokenService {

    private final FcmTokenRepository fcmTokenRepository;
    private final UserRepository userRepository;

    public FcmTokenService(
            FcmTokenRepository fcmTokenRepository,
            UserRepository userRepository) {
        this.fcmTokenRepository = fcmTokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void registerToken(
            String email,
            RegisterFcmTokenRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        String token = request.getToken().trim();

        FcmToken fcmToken = fcmTokenRepository.findByToken(token)
                .orElseGet(FcmToken::new);

        fcmToken.setToken(token);
        fcmToken.setUser(user);
        fcmToken.setActive(true);

        fcmTokenRepository.save(fcmToken);
    }
}

