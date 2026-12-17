package com.example.task_service.exception;

public class NoTaskException extends RuntimeException {
    public NoTaskException(String message) {
        super(message);
    }
}
