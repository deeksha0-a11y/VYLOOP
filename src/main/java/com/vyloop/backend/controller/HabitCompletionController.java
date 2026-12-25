package com.vyloop.backend.controller;

import com.vyloop.backend.model.HabitCompletion;
import com.vyloop.backend.service.HabitCompletionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/habits")
public class HabitCompletionController {

    private final HabitCompletionService completionService;

    public HabitCompletionController(
            HabitCompletionService completionService) {
        this.completionService = completionService;
    }

    @PostMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> completeHabit(
            @PathVariable Long id,
            Authentication authentication) {

        HabitCompletion completion = completionService.completeHabit(
                id, authentication.getName());

        return Map.of(
                "message", "Habit completed successfully",
                "habitId", id,
                "completedDate", completion.getCompletedDate()
        );
    }
}