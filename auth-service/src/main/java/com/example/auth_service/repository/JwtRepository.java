package com.example.auth_service.repository;

import com.example.auth_service.dto.JwtHashUserIdDto;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Component
public interface JwtRepository {
    String save(Long userId, String jwtHash);
    Optional<String> getByUserId(Long userId);
}
