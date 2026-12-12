package com.example.auth_service.dto;

import jakarta.persistence.*;

@Entity
@Table(name = "jwt")
public class JwtRefreshDto {
    @Id()
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "jwt_hash", nullable = false, unique = true)
    private String jwtHash;

    public JwtRefreshDto() {
    }

    public JwtRefreshDto(Long userId, String jwtHash) {
        this.userId = userId;
        this.jwtHash = jwtHash;
    }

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
}
