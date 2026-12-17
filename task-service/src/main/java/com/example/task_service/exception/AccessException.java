package com.example.task_service.exception;

public class AccessException extends RuntimeException {
    private String message;
    public AccessException(String message) {
        super(message);
    }
}
