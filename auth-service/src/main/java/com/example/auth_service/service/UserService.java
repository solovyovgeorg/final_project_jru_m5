package com.example.auth_service.service;

import com.example.auth_service.exception.UserAlreadyExistEx;
import com.example.auth_service.exception.UserServiceException;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public Optional<User> getByName(String name) {
        return repository.getByName(name);
    }

    public User saveUser(User user) {
        if (repository.getByName(user.getName()).isPresent()) {
            throw new UserAlreadyExistEx(user.getName());
        }
        return repository.save(user);
    }

    public Optional<User> getById(String id) {
        try {
            Long idValue = Long.parseLong(id);
            return repository.getById(idValue);
        } catch (NumberFormatException e) {
            throw new UserServiceException("Error parsing for id: " + id);
        }
    }
}
