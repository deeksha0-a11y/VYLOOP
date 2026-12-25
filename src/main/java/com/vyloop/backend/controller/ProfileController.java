
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.ProfileResponse;
import com.vyloop.backend.dto.ProfileUpdateRequest;
import com.vyloop.backend.service.ProfileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    public static class PhoneVerificationRequest {

        @NotBlank
        private String firebaseIdToken;

        public String getFirebaseIdToken() {
            return firebaseIdToken;
        }

        public void setFirebaseIdToken(String firebaseIdToken) {
            this.firebaseIdToken = firebaseIdToken;
        }
    }

    @GetMapping
    public ProfileResponse getProfile(Authentication authentication) {
        return profileService.getProfile(authentication.getName());
    }

    @PutMapping
    public ProfileResponse updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileUpdateRequest request) {

        return profileService.updateProfile(
                authentication.getName(), request);
    }

    @PostMapping("/verify-phone")
    public ResponseEntity<ProfileResponse> verifyPhoneNumber(
            Authentication authentication,
            @Valid @RequestBody PhoneVerificationRequest request) {

        ProfileResponse response =
                profileService.verifyPhoneNumber(
                        authentication.getName(),
                        request.getFirebaseIdToken()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping(
        value = "/picture",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ProfileResponse uploadProfilePicture(
            Authentication authentication,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        return profileService.uploadProfilePicture(
                authentication.getName(), file);
    }

    @DeleteMapping("/picture")
    public ProfileResponse removeProfilePicture(
            Authentication authentication) {

        return profileService.removeProfilePicture(
                authentication.getName());
    }
}
