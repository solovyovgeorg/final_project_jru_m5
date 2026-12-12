package com.example.auth_service.repository;

import com.example.auth_service.dto.JwtRefreshDto;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface JwtRepository extends CrudRepository <JwtRefreshDto, Long>{
    Optional<JwtRefreshDto> getByUserId(Long userId);
}
