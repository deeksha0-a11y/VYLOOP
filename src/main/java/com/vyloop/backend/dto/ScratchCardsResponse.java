package com.vyloop.backend.dto;

import java.util.List;

public record ScratchCardsResponse(
        int currentPoints,
        int pointsRequired,
        List<ScratchCardResponse> cards) {
}
