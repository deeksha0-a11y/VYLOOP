package com.vyloop.backend.controller;

import com.vyloop.backend.dto.HabitStreakResponse;
import com.vyloop.backend.service.HabitStreakService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/habits")
public class HabitStreakController {

    private final HabitStreakService streakService;

    public HabitStreakController(HabitStreakService streakService) {
        this.streakService = streakService;
    }

    @GetMapping("/{id}/streak")
    public HabitStreakResponse getStreak(
            @PathVariable Long id,
            Authentication authentication) {

        return streakService.getStreak(
                id, authentication.getName());
    }
}