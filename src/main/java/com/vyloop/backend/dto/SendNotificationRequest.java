
package com.vyloop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SendNotificationRequest {

    @NotBlank(message = "Notification title is required")
    @Size(max = 100)
    private String title;

    @NotBlank(message = "Notification message is required")
    @Size(max = 500)
    private String body;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
