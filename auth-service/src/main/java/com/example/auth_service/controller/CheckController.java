package com.example.auth_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
public class CheckController {
    @GetMapping("api/me")
    public ResponseEntity<String> me() {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok().body("me(id) is: " + authentication.getName() + " my roles is: " + authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(", ")));
    }
}
