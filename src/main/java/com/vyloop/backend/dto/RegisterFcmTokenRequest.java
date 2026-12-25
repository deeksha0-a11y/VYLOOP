
package com.vyloop.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class RegisterFcmTokenRequest {

    @NotBlank(message = "FCM token is required")
    private String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
