package com.example.auth_service.controller;

import com.example.auth_service.dto.JwtResponseDto;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.service.AuthenticationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
public class SecurityController {
    private static final Logger log = LoggerFactory.getLogger(SecurityController.class);
    private final AuthenticationService authService;

    public SecurityController(AuthenticationService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> Login(@Valid @RequestBody LoginRequest request) {
        JwtResponseDto jwtResponseDto = authService.login(request);
        return ResponseEntity.ok(jwtResponseDto);
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("created");
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponseDto> refresh(@RequestHeader(name = "Authorization") String token) {
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            return ResponseEntity.ok(authService.refresh(token.substring(7)));
        }
        throw new AuthException("Token is invalid");

    }
}
