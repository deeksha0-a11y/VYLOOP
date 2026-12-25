package com.vyloop.backend.dto;

public record ScratchClaimResponse(
        ScratchCardResponse card,
        int currentPoints,
        boolean alreadyScratched) {
}
