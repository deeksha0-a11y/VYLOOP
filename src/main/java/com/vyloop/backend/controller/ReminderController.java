package com.vyloop.backend.controller;

import com.vyloop.backend.dto.CreateReminderRequest;
import com.vyloop.backend.dto.ReminderResponse;
import com.vyloop.backend.dto.PageResponse;
import com.vyloop.backend.service.ReminderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.vyloop.backend.util.PageRequests;


@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping
    public ResponseEntity<ReminderResponse> createReminder(
            Authentication authentication,
            @Valid @RequestBody CreateReminderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reminderService.createReminder(
                        authentication.getName(), request));
    }

    @GetMapping
    public PageResponse<ReminderResponse> getMyReminders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return PageResponse.from(reminderService.getMyReminders(
                authentication.getName(),
                PageRequests.of(page, size,
                        Sort.by(Sort.Direction.ASC, "reminderTime"))));
    }

    @GetMapping("/{id}")
    public ReminderResponse getReminder(
            @PathVariable Long id,
            Authentication authentication) {

        return reminderService.getReminder(
                id, authentication.getName());
    }

    @PutMapping("/{id}")
    public ReminderResponse updateReminder(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody CreateReminderRequest request) {

        return reminderService.updateReminder(
                id, authentication.getName(), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(
            @PathVariable Long id,
            Authentication authentication) {

        reminderService.deleteReminder(
                id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ReminderResponse markCompleted(
            @PathVariable Long id,
            Authentication authentication) {

        return reminderService.markCompleted(
                id, authentication.getName());
    }
}
