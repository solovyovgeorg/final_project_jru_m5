package com.example.auth_service.service;

import com.example.auth_service.dto.JwtResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.exception.UserServiceNFE;
import com.example.auth_service.model.*;
import com.example.auth_service.repository.JwtRepository;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthenticationService {
    private final JwtProvider provider;
    private final UserService userService;
    private final JwtRepository jwtRepository;
    private final PasswordEncoder encoder;
    private final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(JwtProvider provider, UserService userService, JwtRepository jwtRepository, PasswordEncoder encoder) {
        this.provider = provider;
        this.userService = userService;
        this.jwtRepository = jwtRepository;
        this.encoder = encoder;
    }

    public JwtResponse login(LoginRequest loginRequest) {
        final User findedUser = userService.getByName(loginRequest.getName()).orElseThrow(() -> new UserServiceNFE("User not found"));
        if (encoder.matches(loginRequest.getPassword(), findedUser.getPassword())) {
            String accessToken = provider.generateAccessToken(findedUser);
            String refreshToken = provider.generateRefreshToken(findedUser);
            jwtRepository.save(findedUser.getId(),refreshToken);
            return new JwtResponse(accessToken, refreshToken);
        }
        throw new AuthException("Pass is wrong!");
    }

    public void register(RegisterRequest request) {
        final Set<Role> roles = Set.of(new Role("USER"));
        final String hashPass = encoder.encode(request.getPassword());
        final User user = new User(request.getName(), hashPass, roles);
        userService.saveUser(user);
    }

    public JwtResponse refresh(String refreshToken) {
        if (provider.validateRefreshToken(refreshToken)) {
            final Claims refClaims = provider.getRefreshClaims(refreshToken);
            final String userId = refClaims.getSubject();
            final User user = userService.getById(userId)
                    .orElseThrow(() -> new UserServiceNFE("User not found!"));
            final String jwtHash= jwtRepository.getByUserId(Long.parseLong(userId))
                    .orElseThrow(()-> new AuthException("Access revoked!"));
            if (!refreshToken.equals(jwtHash)) {
                throw new AuthException("Access revoked!");
            }
            String accessToken = provider.generateAccessToken(user);
            String newRefreshToken = provider.generateRefreshToken(user);
            jwtRepository.save(user.getId(), newRefreshToken);
            return new JwtResponse(accessToken, newRefreshToken);
        }
        throw new AuthException("Refresh is invalid!");
    }
}
