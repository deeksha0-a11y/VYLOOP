
package com.vyloop.backend.dto;

import java.time.LocalDateTime;

public record ScratchCardResponse(
        Long id,
        String title,
        boolean unlocked,
        boolean scratched,
        boolean rewardGranted,
        String rewardDescription,
        Integer rewardPoints,
        String couponCode,
        LocalDateTime scratchedAt,
        String productName,
        String productUrl,
        String productImageUrl,
        Integer milestonePoints
) {
}
