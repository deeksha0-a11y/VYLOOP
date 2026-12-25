package com.vyloop.backend.controller;

import com.vyloop.backend.dto.CreateGoalRequest;
import com.vyloop.backend.dto.GoalResponse;
import com.vyloop.backend.dto.PageResponse;
import com.vyloop.backend.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.vyloop.backend.util.PageRequests;
import com.vyloop.backend.dto.UpdateGoalStatusRequest;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse createGoal(
            Authentication authentication,
            @Valid @RequestBody CreateGoalRequest request) {
        return goalService.createGoal(
                authentication.getName(), request);
    }

    @GetMapping
    public PageResponse<GoalResponse> getMyGoals(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.from(goalService.getMyGoals(
                authentication.getName(),
                PageRequests.of(page, size,
                        Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/{id}")
    public GoalResponse getGoal(
            @PathVariable Long id,
            Authentication authentication) {
        return goalService.getGoal(id, authentication.getName());
    }

    @PutMapping("/{id}")
    public GoalResponse updateGoal(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody CreateGoalRequest request) {
        return goalService.updateGoal(
                id, authentication.getName(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGoal(
            @PathVariable Long id,
            Authentication authentication) {
        goalService.deleteGoal(id, authentication.getName());
    }
    @PatchMapping("/{id}/status")
public GoalResponse updateGoalStatus(
        @PathVariable Long id,
        Authentication authentication,
        @Valid @RequestBody UpdateGoalStatusRequest request) {

    return goalService.updateGoalStatus(
            id, authentication.getName(), request);
}
}