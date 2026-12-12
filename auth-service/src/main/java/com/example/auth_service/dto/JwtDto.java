package com.example.auth_service.dto;

import jakarta.persistence.*;

@Entity
@Table(name = "jwt")
public class JwtDto {
    @Id()
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id")
    private Long userId;
    @Column(name = "jwt_hash")
    private String jwtHash;

    public JwtDto() {
    }

    public JwtDto(Long userId, String jwtHash) {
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
