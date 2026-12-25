package com.example.auth_service.service;

import com.example.auth_service.dto.UserResponseDto;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.exception.UserAlreadyExistEx;
import com.example.auth_service.exception.UserNotFoundEx;
import com.example.auth_service.model.Role;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.RoleRepository;
import com.example.auth_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository repository, RoleRepository roleRepository) {
        this.repository = repository;
        this.roleRepository = roleRepository;
    }

    public User getByName(String name) {
        User user = repository.getByName(name)
                .orElseThrow(() -> new UserNotFoundEx("Not found user: " + name));
        return user;
    }

    public UserResponseDto saveUser(User user) {
        if (repository.getByName(user.getName()).isPresent()) {
            throw new UserAlreadyExistEx("User "+ user.getName() + " already exist");
        }
        UserResponseDto dto = userToResponseDto(repository.save(user));
        return dto;
    }

    public User getById(Long id) {
        return repository.getById(id)
                .orElseThrow(() -> new UserNotFoundEx("Not found userId: " + id.toString()));
    }

    public UserResponseDto getDtoById(Long id) {
        User user = repository.getById(id)
                .orElseThrow(() -> new UserNotFoundEx("Not found userId: " + id.toString()));
        return userToResponseDto(user);
    }

    public List<UserResponseDto> getAllUsersDto() {
        List<User> users = repository.findAll();
        return users.stream()
                .map(this::userToResponseDto)
                .collect(Collectors.toUnmodifiableList());
    }

    public void deleteUserById(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void addUserRole(Long id, String roleString) {
        Role role = roleRepository.getByAuthority(roleString.toUpperCase())
                .orElseThrow(() -> new AuthException("Role " + roleString + " not found"));
        User user = repository.getById(id)
                .orElseThrow(() -> new UserNotFoundEx("Not found: " + id.toString()));
        user.getRoles().add(role);
        repository.save(user);
    }

    @Transactional
    public void deleteUserRole(Long id, String roleString) {
        Role role = roleRepository.getByAuthority(roleString.toUpperCase())
                .orElseThrow(() -> new AuthException("Role " + roleString + " not found"));
        User user = repository.getById(id)
                .orElseThrow(() -> new UserNotFoundEx("Not found: " + id.toString()));
        user.getRoles().remove(role);
        repository.save(user);
    }

    private UserResponseDto userToResponseDto(User user) {
        UserResponseDto userResponseDto = new UserResponseDto();
        userResponseDto.setName(user.getName());
        userResponseDto.setId(user.getId());
        userResponseDto.setEmail(user.getEmail());
        userResponseDto.setRoles(user.getRoles());
        return userResponseDto;
    }
}
