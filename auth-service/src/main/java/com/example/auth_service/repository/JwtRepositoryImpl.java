package com.example.auth_service.repository;

import com.example.auth_service.dto.JwtHashUserIdDto;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Optional;

@Component
public class JwtRepositoryImpl implements JwtRepository {
    private HashMap<Long, String> map = new HashMap<>();
    @Override
    public String save(Long userId, String jwtHash) {
        map.put(userId,jwtHash);
        return map.get(userId);
    }

    @Override
    public Optional<String> getByUserId(Long userId) {
        return Optional.of(map.get(userId));
    }
}
