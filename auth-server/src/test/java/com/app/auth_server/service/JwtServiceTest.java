package com.app.auth_server.service;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private UserDetails userDetails;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(tokenBlacklistService);
        
        // Test için gerekli değerleri set ediyoruz
        ReflectionTestUtils.setField(jwtService, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationInMs", 3600000L); // 1 saat
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpirationInMs", 86400000L); // 24 saat
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        // Arrange
        String uid = "testUser";
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "USER");

        // Act
        String token = jwtService.generateToken(uid, claims);

        // Assert
        assertNotNull(token);
        assertTrue(jwtService.validateToken(token));
        assertEquals(uid, jwtService.extractUsername(token));
    }

    @Test
    void generateRefreshToken_ShouldCreateValidToken() {
        // Arrange
        String uid = "testUser";
        Map<String, Object> claims = new HashMap<>();

        // Act
        String refreshToken = jwtService.generateRefreshToken(uid, claims);

        // Assert
        assertNotNull(refreshToken);
        assertTrue(jwtService.validateToken(refreshToken));
    }

    @Test
    void validateToken_WithBlacklistedToken_ShouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken("testUser", new HashMap<>());
        when(tokenBlacklistService.isTokenBlacklisted(token)).thenReturn(true);

        // Act
        boolean isValid = jwtService.validateToken(token);

        // Assert
        assertFalse(isValid);
        verify(tokenBlacklistService).isTokenBlacklisted(token);
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        // Arrange
        String invalidToken = "invalid.token.string";

        // Act
        boolean isValid = jwtService.validateToken(invalidToken);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void getClaimsFromToken_ShouldReturnValidClaims() {
        // Arrange
        String uid = "testUser";
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ADMIN");
        String token = jwtService.generateToken(uid, claims);

        // Act
        Claims extractedClaims = jwtService.getClaimsFromToken(token);

        // Assert
        assertNotNull(extractedClaims);
        assertEquals(uid, extractedClaims.getSubject());
        assertEquals("ADMIN", extractedClaims.get("role"));
    }

    @Test
    void isTokenValid_WithValidTokenAndMatchingUser_ShouldReturnTrue() {
        // Arrange
        String username = "testUser";
        when(userDetails.getUsername()).thenReturn(username);
        String token = jwtService.generateToken(username, new HashMap<>());

        // Act
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void isTokenValid_WithValidTokenAndNonMatchingUser_ShouldReturnFalse() {
        // Arrange
        String username = "testUser";
        when(userDetails.getUsername()).thenReturn("differentUser");
        String token = jwtService.generateToken(username, new HashMap<>());

        // Act
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void invalidateToken_ShouldInvalidateToken() {
        // Arrange
        String token = jwtService.generateToken("testUser", new HashMap<>());
        assertTrue(jwtService.validateToken(token));

        // Act
        jwtService.invalidateToken(token);

        // Assert
        assertFalse(jwtService.validateToken(token));
    }
}
