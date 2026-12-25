package com.vyloop.backend.controller;

import com.vyloop.backend.dto.RegisterRequest;
import com.vyloop.backend.dto.RegisterResponse;
import com.vyloop.backend.dto.LoginRequest;
import com.vyloop.backend.dto.LoginResponse;
import com.vyloop.backend.dto.RefreshRequest;
import com.vyloop.backend.dto.RefreshResponse;

import com.vyloop.backend.model.User;
import com.vyloop.backend.service.UserService;
import com.vyloop.backend.service.RefreshTokenService;
import com.vyloop.backend.security.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(
            UserService userService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.userService = userService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        User savedUser = userService.registerUser(user);

        RegisterResponse response = new RegisterResponse();
        response.setId(savedUser.getId());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());

        return response;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        User user = userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        String accessToken =
                jwtService.generateToken(user.getEmail());

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);

        return response;
    }

    @PostMapping("/refresh")
    public RefreshResponse refresh(
            @Valid @RequestBody RefreshRequest request) {

        RefreshTokenService.RotationResult result =
                refreshTokenService.rotateRefreshToken(
                        request.getRefreshToken()
                );

        String newAccessToken =
                jwtService.generateToken(result.user().getEmail());

        RefreshResponse response = new RefreshResponse();
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(result.refreshToken());

        return response;
    }
    @PostMapping("/logout")
public String logout(
        @Valid @RequestBody RefreshRequest request) {

    refreshTokenService.revokeRefreshToken(
            request.getRefreshToken()
    );

    return "Logout successful";
}
}