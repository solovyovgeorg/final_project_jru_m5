package com.example.auth_service.service;

import com.example.auth_service.dto.JwtDto;
import com.example.auth_service.dto.JwtResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.exception.UserNotFoundEx;
import com.example.auth_service.model.*;
import com.example.auth_service.repository.JwtRepository;
import com.example.auth_service.repository.RoleRepository;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class AuthenticationService {
    private final JwtProvider provider;
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final JwtRepository jwtRepository;
    private final PasswordEncoder encoder;
    private final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(JwtProvider provider, UserService userService, RoleRepository roleRepository, JwtRepository jwtRepository, PasswordEncoder encoder) {
        this.provider = provider;
        this.userService = userService;
        this.roleRepository = roleRepository;
        this.jwtRepository = jwtRepository;
        this.encoder = encoder;
    }

    public JwtResponse login(LoginRequest loginRequest) {
        final User findedUser = userService.getByName(loginRequest.getName()).orElseThrow(() -> new UserNotFoundEx(loginRequest.getName()));
        if (encoder.matches(loginRequest.getPassword(), findedUser.getPassword())) {
            String accessToken = provider.generateAccessToken(findedUser);
            String refreshToken = provider.generateRefreshToken(findedUser);
            jwtRepository.save(new JwtDto(findedUser.getId(), refreshToken));
            return new JwtResponse(accessToken, refreshToken);
        }
        throw new AuthException("Pass is wrong!");
    }

    public void register(RegisterRequest request) {
        final Role defaultRole = roleRepository.getByAuthority("USER").orElseThrow(() ->new AuthException("Role is invalid"));
        final String hashPass = encoder.encode(request.getPassword());
        final User user = new User(request.getName(), hashPass, Set.of(defaultRole));
        userService.saveUser(user);
    }

    public JwtResponse refresh(String refreshToken) {
        if (provider.validateRefreshToken(refreshToken)) {
            final Claims refClaims = provider.getRefreshClaims(refreshToken);
            final String userId = refClaims.getSubject();
            final User user = userService.getById(userId)
                    .orElseThrow(() -> new UserNotFoundEx(userId));
            final String jwtHash= jwtRepository.getByUserId(Long.parseLong(userId))
                    .orElseThrow(()-> new AuthException("Access revoked!"));
            if (!refreshToken.equals(jwtHash)) {
                throw new AuthException("Access revoked!");
            }
            String accessToken = provider.generateAccessToken(user);
            String newRefreshToken = provider.generateRefreshToken(user);
            jwtRepository.save(new JwtDto(user.getId(),newRefreshToken));
            return new JwtResponse(accessToken, newRefreshToken);
        }
        throw new AuthException("Refresh is invalid!");
    }
}
