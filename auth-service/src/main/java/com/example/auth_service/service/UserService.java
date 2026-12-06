package com.example.auth_service.service;

import com.example.auth_service.exception.UserServiceNFE;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public Optional<User> getByName(String name) {
        return repository.getByName(name);
    }

    public User saveUser(User user) {
        return repository.save(user);
    }

    public Optional<User> getById(String id) {
        try {
            Long idValue = Long.parseLong(id);
            return repository.getById(idValue);
        } catch (NumberFormatException e) {
            throw new UserServiceNFE("Invalid format of id");
        }
    }
}
