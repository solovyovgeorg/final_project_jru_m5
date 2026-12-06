package com.example.auth_service.exception;

public class UserServiceNFE extends RuntimeException {
    public UserServiceNFE(String message) {
        super(message);
    }
}
