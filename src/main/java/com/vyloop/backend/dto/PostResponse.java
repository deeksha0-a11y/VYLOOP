
package com.vyloop.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
        Long id,
        Long userId,
        String userName,
        String profilePictureUrl,
        String caption,
        String imageUrl,
        String audience,
        LocalDateTime createdAt,
        List<Long> recipientIds,
        long likeCount,
        boolean likedByMe,
        long commentCount
) {
}
