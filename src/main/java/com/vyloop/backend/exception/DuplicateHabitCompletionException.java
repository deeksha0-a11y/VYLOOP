package com.vyloop.backend.exception;

public class DuplicateHabitCompletionException extends RuntimeException {

    public DuplicateHabitCompletionException(String message) {
        super(message);
    }
}