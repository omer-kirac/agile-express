package com.app.project_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.util.StringUtils;
import com.app.project_service.service.TokenBlacklistService;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        log.info("Processing request to: {} {}", request.getMethod(), request.getRequestURI());
        String token = extractToken(request);
        
        if (token != null) {
            log.info("JWT Token found in request");
            if (tokenBlacklistService.isTokenBlacklisted(token)) {
                log.warn("Token is blacklisted");
            } else if (!jwtUtil.validateToken(token)) {
                log.warn("Token validation failed");
            } else {
                try {
                    Authentication auth = jwtUtil.getAuthentication(token);
                    log.info("Authentication successful. User roles: {}", 
                        auth.getAuthorities().stream()
                            .map(Object::toString)
                            .collect(Collectors.joining(", ")));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } catch (Exception e) {
                    log.error("Error during authentication: {}", e.getMessage());
                }
            }
        } else {
            log.info("No JWT Token found in request");
        }
        
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}