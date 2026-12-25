package com.vyloop.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, String> adminDashboard() {

        return Map.of(
                "message", "Welcome to VYLOOP Admin Dashboard",
                "access", "ADMIN"
        );
    }
}