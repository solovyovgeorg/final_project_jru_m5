package com.example.auth_service.repository;

import com.example.auth_service.model.JwtHashEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface JwtRepository extends CrudRepository <JwtHashEntity, Long>{
    Optional<JwtHashEntity> getByUserId(Long userId);
}
