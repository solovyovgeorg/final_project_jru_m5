package com.example.auth_service.dto;

public class RefreshRequestDto {
    private String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public RefreshRequestDto(String token) {
        this.token = token;
    }
}
