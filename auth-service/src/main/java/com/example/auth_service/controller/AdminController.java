package com.example.auth_service.controller;

import com.example.auth_service.dto.UserResponseDto;
import com.example.auth_service.service.UserService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AdminController {
    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("admin/users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> dtoList = userService.getAllUsersDto();
        return ResponseEntity.ok(dtoList);
    }
    @GetMapping("admin/users/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable("id") Long userId) {
        UserResponseDto dto = userService.getDtoById(userId);
        return ResponseEntity.ok().body(dto);
    }
    @DeleteMapping("admin/users/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<String> deleteUserById(@PathVariable("id") Long id){
        userService.deleteUserById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PatchMapping("admin/users/{id}/roles")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<String> addUserRole(@PathVariable("id") Long id, @RequestBody String role) {
        userService.addUserRole(id, role);
        return ResponseEntity.ok("done");
    }

    @DeleteMapping("admin/users/{id}/roles")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<String> deleteUserRole(@PathVariable("id") Long id, @RequestBody String role) {
        userService.deleteUserRole(id, role);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
