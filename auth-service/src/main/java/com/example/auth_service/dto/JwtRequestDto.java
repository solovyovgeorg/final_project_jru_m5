package com.example.auth_service.dto;

public class JwtRequestDto {
    private String type;
    private String refreshToken;

    public JwtRequestDto(String type, String refreshToken) {
        this.type = type;
        this.refreshToken = refreshToken;
    }
    public JwtRequestDto() {
    }

    public String getType() {
        return type;
    }

    public String getRefreshToken() {
        return refreshToken;
    }


    public void setType(String type) {
        this.type = type;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
