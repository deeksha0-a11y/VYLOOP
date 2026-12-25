
package com.vyloop.backend.dto;

import java.time.LocalDateTime;

public class ProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String bio;
    private String phoneNumber;
    private boolean phoneVerified;
    private String profilePictureUrl;
    private LocalDateTime createdAt;
    private Integer points;
    private Integer streaks;

    public ProfileResponse(
            Long id,
            String name,
            String email,
            String bio,
            String phoneNumber,
            boolean phoneVerified,
            String profilePictureUrl,
            LocalDateTime createdAt,
            Integer points,
            Integer streaks) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.phoneNumber = phoneNumber;
        this.phoneVerified = phoneVerified;
        this.profilePictureUrl = profilePictureUrl;
        this.createdAt = createdAt;
        this.points = points;
        this.streaks = streaks;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isPhoneVerified() {
        return phoneVerified;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getPoints() {
        return points;
    }

    public Integer getStreaks() {
        return streaks;
    }
}
