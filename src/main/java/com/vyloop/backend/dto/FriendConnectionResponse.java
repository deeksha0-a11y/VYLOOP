
package com.vyloop.backend.dto;

import com.vyloop.backend.model.FriendRequestStatus;
import java.time.LocalDateTime;

public class FriendConnectionResponse {

    private Long id;
    private Long userId;
    private String name;
    private String profilePictureUrl;
    private FriendRequestStatus status;
    private LocalDateTime createdAt;

    public FriendConnectionResponse(
            Long id,
            Long userId,
            String name,
            String profilePictureUrl,
            FriendRequestStatus status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.profilePictureUrl = profilePictureUrl;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public FriendRequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
