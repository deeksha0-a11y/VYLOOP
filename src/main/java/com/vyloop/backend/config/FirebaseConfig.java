package com.vyloop.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class FirebaseConfig {

    @Value("${FIREBASE_SERVICE_ACCOUNT_JSON:}")
    private String firebaseServiceAccountJson;

    @Bean
    public FirebaseApp firebaseApp() throws IOException {

        if (!FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.getInstance();
        }

        boolean credentialsPresent =
                firebaseServiceAccountJson != null
                && !firebaseServiceAccountJson.isBlank();

        System.out.println(
                "Firebase JSON variable present: " + credentialsPresent
        );

        if (!credentialsPresent) {
            throw new IllegalStateException(
                    "Firebase credentials are missing. "
                    + "Check FIREBASE_SERVICE_ACCOUNT_JSON in Railway."
            );
        }

        GoogleCredentials credentials =
                GoogleCredentials.fromStream(
                        new ByteArrayInputStream(
                                firebaseServiceAccountJson.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        )
                );

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .build();

        return FirebaseApp.initializeApp(options);
    }
}