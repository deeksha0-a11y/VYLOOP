package com.vyloop.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {

        return "Welcome to VYLOOP Social Accountability Platform!";
    }

    @GetMapping("/api/status")
    public String status() {

        return "VYLOOP Backend is Running Successfully!";
    }
}