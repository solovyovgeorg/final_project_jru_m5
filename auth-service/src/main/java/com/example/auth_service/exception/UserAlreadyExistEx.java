package com.example.auth_service.exception;

public class UserAlreadyExistEx extends RuntimeException {
    public UserAlreadyExistEx(String message) {
        super(message);
    }
}
