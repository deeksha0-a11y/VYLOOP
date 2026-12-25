
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.CreateHabitRequest;
import com.vyloop.backend.dto.HabitResponse;
import com.vyloop.backend.service.HabitService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HabitResponse createHabit(
            Authentication authentication,
            @Valid @RequestBody CreateHabitRequest request) {

        return habitService.createHabit(
                authentication.getName(), request);
    }

    @GetMapping
    public List<HabitResponse> getMyHabits(
            Authentication authentication) {

        return habitService.getMyHabits(
                authentication.getName());
    }

    @GetMapping("/{id}")
    public HabitResponse getHabit(
            @PathVariable Long id,
            Authentication authentication) {

        return habitService.getHabit(
                id, authentication.getName());
    }

    @PutMapping("/{id}")
    public HabitResponse updateHabit(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody CreateHabitRequest request) {

        return habitService.updateHabit(
                id, authentication.getName(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHabit(
            @PathVariable Long id,
            Authentication authentication) {

        habitService.deleteHabit(
                id, authentication.getName());
    }
}
