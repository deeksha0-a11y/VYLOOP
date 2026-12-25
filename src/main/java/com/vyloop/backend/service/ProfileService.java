
package com.vyloop.backend.service;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;

import com.vyloop.backend.dto.ProfileResponse;
import com.vyloop.backend.dto.ProfileUpdateRequest;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final ProfilePictureStorageService pictureStorageService;
    private final FirebaseApp firebaseApp;

    public ProfileService(
            UserRepository userRepository,
            ProfilePictureStorageService pictureStorageService,
            FirebaseApp firebaseApp) {

        this.userRepository = userRepository;
        this.pictureStorageService = pictureStorageService;
        this.firebaseApp = firebaseApp;
    }

    // GET PROFILE
    public ProfileResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return convertToResponse(user);
    }

    // UPDATE PROFILE
    @Transactional
    public ProfileResponse updateProfile(
            String email,
            ProfileUpdateRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().equals(user.getPhoneNumber())) {

            throw new IllegalArgumentException(
                    "Please verify your new mobile number before saving it."
            );
        }

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // VERIFY MOBILE NUMBER USING FIREBASE OTP
    @Transactional
    public ProfileResponse verifyPhoneNumber(
            String email,
            String firebaseIdToken) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        try {

            FirebaseToken decodedToken =
                    FirebaseAuth.getInstance(firebaseApp)
                            .verifyIdToken(firebaseIdToken);

            Object phoneClaim =
                    decodedToken.getClaims().get("phone_number");

            if (!(phoneClaim instanceof String phoneNumber)
                    || phoneNumber.isBlank()) {

                throw new IllegalArgumentException(
                        "Verified mobile number not found."
                );
            }

            List<User> existingUsers =
                    userRepository.findByPhoneNumberAndPhoneVerifiedTrue(
                            phoneNumber
                    );

            boolean alreadyUsed = existingUsers.stream()
                    .anyMatch(existing ->
                            !existing.getId().equals(user.getId()));

            if (alreadyUsed) {

                throw new IllegalArgumentException(
                        "This mobile number is already linked to another account."
                );
            }

            user.setPhoneNumber(phoneNumber);
            user.setPhoneVerified(true);

            User updatedUser = userRepository.save(user);

            return convertToResponse(updatedUser);

        } catch (IllegalArgumentException e) {

            throw e;

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "Mobile number verification failed."
            );
        }
    }

    // UPLOAD PROFILE PICTURE
    @Transactional
    public ProfileResponse uploadProfilePicture(
            String email,
            MultipartFile file) throws IOException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String pictureUrl = pictureStorageService.store(file);

        user.setProfilePictureUrl(pictureUrl);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // REMOVE PROFILE PICTURE
    @Transactional
    public ProfileResponse removeProfilePicture(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setProfilePictureUrl(null);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // CONVERT USER TO PROFILE RESPONSE
    private ProfileResponse convertToResponse(User user) {

        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getBio(),
                user.getPhoneNumber(),
                user.isPhoneVerified(),
                user.getProfilePictureUrl(),
                user.getCreatedAt(),
                user.getPoints(),
                user.getStreaks()
        );
    }
}
