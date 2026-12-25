package com.vyloop.backend.controller;

import com.vyloop.backend.dto.ScratchCardsResponse;
import com.vyloop.backend.dto.ScratchClaimResponse;
import com.vyloop.backend.service.ScratchCardService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scratch-cards")
public class ScratchCardController {

    private final ScratchCardService scratchCardService;

    public ScratchCardController(ScratchCardService scratchCardService) {
        this.scratchCardService = scratchCardService;
    }

    @GetMapping
    public ScratchCardsResponse getCards(Authentication authentication) {
        return scratchCardService.getCards(authentication.getName());
    }

    @PostMapping("/{couponId}/scratch")
    public ResponseEntity<ScratchClaimResponse> scratch(
            Authentication authentication,
            @PathVariable Long couponId) {
        ScratchClaimResponse result = scratchCardService.scratch(
                authentication.getName(), couponId);
        HttpStatus status = result.alreadyScratched()
                ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result);
    }
}
