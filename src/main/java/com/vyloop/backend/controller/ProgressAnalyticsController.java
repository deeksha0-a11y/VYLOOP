package com.vyloop.backend.controller;

import com.vyloop.backend.dto.ProgressAnalyticsResponse;
import com.vyloop.backend.service.ProgressAnalyticsService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class ProgressAnalyticsController {

    private final ProgressAnalyticsService analyticsService;

    public ProgressAnalyticsController(
            ProgressAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public ProgressAnalyticsResponse getAnalytics(
            Authentication authentication) {

        String email = authentication.getName();

        return analyticsService.getAnalytics(email);
    }
}
