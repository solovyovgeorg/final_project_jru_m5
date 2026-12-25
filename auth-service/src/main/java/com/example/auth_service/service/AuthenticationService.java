package com.example.auth_service.service;

import com.example.auth_service.model.JwtHashEntity;
import com.example.auth_service.dto.JwtResponseDto;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.exception.AppException;
import com.example.auth_service.exception.AuthException;
import com.example.auth_service.security.JwtProvider;
import com.example.auth_service.model.*;
import com.example.auth_service.repository.JwtRepository;
import com.example.auth_service.repository.RoleRepository;
import io.jsonwebtoken.Claims;
import io.micrometer.core.instrument.MeterRegistry;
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
    private final MeterRegistry meterRegistry;
    private final String HASH_ALGORITHM = "SHA-256";
    private final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(JwtProvider provider, UserService userService, RoleRepository roleRepository, JwtRepository jwtRepository, PasswordEncoder encoder, MeterRegistry meterRegistry) {
        this.provider = provider;
        this.userService = userService;
        this.roleRepository = roleRepository;
        this.jwtRepository = jwtRepository;
        this.encoder = encoder;
        this.meterRegistry = meterRegistry;
    }

    public JwtResponseDto login(LoginRequest loginRequest) {
        User user = userService.getByName(loginRequest.getName());
        if (encoder.matches(loginRequest.getPassword(), user.getPassword())) {
            String accessToken = provider.generateAccessToken(user);
            String refreshToken = provider.generateRefreshToken(user);
            String hashRefreshToken = hashToken(refreshToken);
            jwtRepository.save(new JwtHashEntity(user.getId(), hashRefreshToken));
            meterRegistry.counter("jwt.emission").increment();
            logger.info("User {} login succesful",user.getName());
            return new JwtResponseDto(accessToken, refreshToken);
        }
        throw new AuthException("Pass is wrong!");
    }

    public void register(RegisterRequest request) {
        final Role defaultRole = roleRepository.getByAuthority("USER").orElseThrow(() ->new AuthException("Role is null"));
        final String hashPass = encoder.encode(request.getPassword());
        final User user = new User(request.getName(), hashPass, request.getEmail(), Set.of(defaultRole));
        userService.saveUser(user);
        meterRegistry.counter("user.created").increment();
        logger.info("User {} registered", user.getName());
    }

    @Transactional
    public JwtResponseDto refresh(String refreshToken) {
        if (provider.validateRefreshToken(refreshToken)) {
            final Claims refClaims = provider.getRefreshClaims(refreshToken);
            final Long userId = refClaims.get("userId", Long.class);
            final User user = userService.getById(userId);
            final JwtHashEntity jwtHash= jwtRepository.getByUserId(userId)
                    .orElseThrow(()-> new AuthException("Refresh token (saved hash) not found"));
            if (!hashIsEqual(jwtHash.getJwtHash(), hashToken(refreshToken))) {
                throw new AuthException("Refresh token (hash's) not equals");
            }
            String accessToken = provider.generateAccessToken(user);
            String newRefreshToken = provider.generateRefreshToken(user);
            jwtHash.setJwtHash(hashToken(newRefreshToken));
            jwtRepository.save(jwtHash);
            logger.info("Refresh token updated for user {}", user.getName());
            meterRegistry.counter("user.jwt.emission").increment();
            return new JwtResponseDto(accessToken, newRefreshToken);
        }
        throw new AuthException("Refresh token is invalid");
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
