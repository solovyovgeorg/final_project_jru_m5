package com.example.auth_service.controller;
import com.example.auth_service.dto.JwtResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.service.AuthenticationService;
import com.example.auth_service.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
public class SecurityController {
    private static final Logger log = LoggerFactory.getLogger(SecurityController.class);
    private final AuthenticationService authService;
    private final UserService userService;

    public SecurityController(AuthenticationService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("api/login")
    public ResponseEntity<JwtResponse> Login(@RequestBody LoginRequest request) {
        JwtResponse jwtResponse = authService.login(request);
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("api/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("Created");
    }
    @PostMapping("api/refresh")
    public ResponseEntity<JwtResponse> refresh(@RequestHeader(name = "Authorization") String token){
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            return ResponseEntity.ok(authService.refresh(token.substring(7)));
        }
      throw new AuthException("Token is invalid");

    }
}
