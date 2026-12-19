package com.example.auth_service.service;

import com.example.auth_service.dto.JwtRefreshDto;
import com.example.auth_service.dto.JwtResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AppException;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.exception.UserNotFoundEx;
import com.example.auth_service.security.JwtProvider;
import com.example.auth_service.model.*;
import com.example.auth_service.repository.JwtRepository;
import com.example.auth_service.repository.RoleRepository;
import io.jsonwebtoken.Claims;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

@Service
public class AuthenticationService {
    private final JwtProvider provider;
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final JwtRepository jwtRepository;
    private final PasswordEncoder encoder;
    private final String HASH_ALGORITHM = "SHA-256";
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
            String hashRefreshToken = hashToken(refreshToken);
            jwtRepository.save(new JwtRefreshDto(findedUser.getId(), hashRefreshToken));
            return new JwtResponse(accessToken, refreshToken);
        }
        throw new AuthException("Pass is wrong!");
    }

    public void register(RegisterRequest request) {
        final Role defaultRole = roleRepository.getByAuthority("USER").orElseThrow(() ->new AuthException("Role is null"));
        final String hashPass = encoder.encode(request.getPassword());
        final User user = new User(request.getName(), hashPass, request.getEmail(), Set.of(defaultRole));
        userService.saveUser(user);
    }

    @Transactional
    public JwtResponse refresh(String refreshToken) {
        if (provider.validateRefreshToken(refreshToken)) {
            final Claims refClaims = provider.getRefreshClaims(refreshToken);
            final String userId = refClaims.getSubject();
            final Long userIdLongValue = Long.parseLong(userId);
            final User user = userService.getById(userId)
                    .orElseThrow(() -> new UserNotFoundEx(userId));
            final JwtRefreshDto jwtHash= jwtRepository.getByUserId(userIdLongValue)
                    .orElseThrow(()-> new AuthException("Refresh token (saved hash) not found: " + refreshToken));
            if (!hashIsEqual(jwtHash.getJwtHash(), hashToken(refreshToken))) {
                throw new AuthException("Refresh token (hash's) not equals: " + refreshToken + " - " + jwtHash.getJwtHash());
            }
            String accessToken = provider.generateAccessToken(user);
            String newRefreshToken = provider.generateRefreshToken(user);
            jwtHash.setJwtHash(hashToken(newRefreshToken));
            return new JwtResponse(accessToken, newRefreshToken);
        }
        throw new AuthException("Refresh token is invalid: " + refreshToken);
    }
    private String hashToken(String token) {
        try {
            final MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new AppException(e.getMessage());
        }

    }
    private boolean hashIsEqual (String hashA, String hashB) {
            return MessageDigest.isEqual(
                    hashA.getBytes(StandardCharsets.UTF_8),
                    hashB.getBytes(StandardCharsets.UTF_8)
            );
    }
}
