package com.example.auth_service.repository;

import com.example.auth_service.model.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> getById(Long userId);
    Optional<User> getByName(String name);
    List<User> findAll();
    boolean existsByName(String username);
}
