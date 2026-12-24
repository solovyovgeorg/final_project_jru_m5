package com.example.task_service.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtFilter extends OncePerRequestFilter {
    private final String AUTHORIZATION = "Authorization";
    private final JwtProviderLite jwtProviderLite;
    private final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    public JwtFilter(JwtProviderLite jwtProviderLite) {
        this.jwtProviderLite = jwtProviderLite;
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().startsWith("/actuator/");
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
           final String token = getTokenFromRequest(request);
           if (token != null && jwtProviderLite.validateAccessToken(token)) {
               final Claims claims = jwtProviderLite.getAccessClaims(token);
               final JwtAuthentication jwtInfoToken = JwtUtils.generate(claims);
               jwtInfoToken.setAuthenticated(true);
               SecurityContextHolder.getContext().setAuthentication(jwtInfoToken);
           }
        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        final String bearer = request.getHeader(AUTHORIZATION);
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }
}
