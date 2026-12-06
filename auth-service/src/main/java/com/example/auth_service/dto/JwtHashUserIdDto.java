package com.example.auth_service.dto;

public class JwtHashUserIdDto {
    private Long userId;
    private String jwtHash;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getJwtHash() {
        return jwtHash;
    }

    public void setJwtHash(String jwtHash) {
        this.jwtHash = jwtHash;
    }

    public JwtHashUserIdDto() {
    }

    public JwtHashUserIdDto(Long userId, String jwtHash) {
        this.userId = userId;
        this.jwtHash = jwtHash;
    }
}
