package com.vyloop.backend.model;

public enum AlarmDuration {
    FIFTEEN_SECONDS(15),
    THIRTY_SECONDS(30),
    SIXTY_SECONDS(60);

    private final int seconds;

    AlarmDuration(int seconds) {
        this.seconds = seconds;
    }

    public int getSeconds() {
        return seconds;
    }
}
