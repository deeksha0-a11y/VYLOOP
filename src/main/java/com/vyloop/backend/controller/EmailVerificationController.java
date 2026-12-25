
package com.vyloop.backend.controller;

import com.vyloop.backend.service.EmailVerificationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class EmailVerificationController {

    private final EmailVerificationService verificationService;

    public EmailVerificationController(
            EmailVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(
            @RequestParam("token") String token) {

        verificationService.verifyEmail(token);

        return ResponseEntity.ok(
                "Your VYLOOP email has been verified successfully!"
        );
    }
}

