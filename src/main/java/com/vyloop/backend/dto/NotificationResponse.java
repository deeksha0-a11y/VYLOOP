
package com.vyloop.backend.dto;

import java.time.LocalDateTime;

public class NotificationResponse {

    private Long id;
    private String title;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;
    private String type;
    private Long postId;
    private String actorName;

    public NotificationResponse(
            Long id,
            String title,
            String message,
            boolean read,
            LocalDateTime createdAt,
            String type,
            Long postId,
            String actorName) {

        this.id = id;
        this.title = title;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
        this.type = type;
        this.postId = postId;
        this.actorName = actorName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getType() {
        return type;
    }

    public Long getPostId() {
        return postId;
    }

    public String getActorName() {
        return actorName;
    }
}
