package com.app.notification_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
@Slf4j
public class JwtUtil {
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            log.debug("Token validation stack trace:", e);
            return false;
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(getSignInKey())
            .build()
            .parseClaimsJws(token)
            .getBody();

        // Daha güvenli bir şekilde userId'yi al
        Long userId;
        Object userIdObj = claims.get("userId");
        if (userIdObj instanceof Integer integer) {
            userId = integer.longValue();
        } else if (userIdObj instanceof Long longValue) {
            userId = longValue;
        } else if (userIdObj instanceof String str) {
            userId = Long.parseLong(str);
        } else {
            throw new IllegalArgumentException("Invalid userId type in JWT token");
        }

        String role = claims.get("role", String.class);
        if (role == null) {
            throw new IllegalArgumentException("Role not found in JWT token");
        }

        CustomUserDetails userDetails = new CustomUserDetails(userId, role);

        return new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities()
        );
    }
}