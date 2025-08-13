package com.app.auth_server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private TokenBlacklistService tokenBlacklistService;
    private static final long JWT_EXPIRATION_MS = 3600000; // 1 saat
    private static final String TEST_TOKEN = "test.jwt.token";
    private static final String BLACKLIST_PREFIX = "blacklist:";

    @BeforeEach
    void setUp() {
        tokenBlacklistService = new TokenBlacklistService(redisTemplate, JWT_EXPIRATION_MS);
    }

    @Test
    void blacklistToken_ShouldAddTokenToBlacklist() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        tokenBlacklistService.blacklistToken(TEST_TOKEN);

        // Assert
        verify(redisTemplate).opsForValue();
        verify(valueOperations).set(
            eq(BLACKLIST_PREFIX + TEST_TOKEN),
            eq("blacklisted"),
            eq(JWT_EXPIRATION_MS),
            eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    void isTokenBlacklisted_WhenTokenExists_ShouldReturnTrue() {
        // Arrange
        when(redisTemplate.hasKey(BLACKLIST_PREFIX + TEST_TOKEN)).thenReturn(true);

        // Act
        boolean result = tokenBlacklistService.isTokenBlacklisted(TEST_TOKEN);

        // Assert
        assertTrue(result);
        verify(redisTemplate).hasKey(BLACKLIST_PREFIX + TEST_TOKEN);
    }

    @Test
    void isTokenBlacklisted_WhenTokenDoesNotExist_ShouldReturnFalse() {
        // Arrange
        when(redisTemplate.hasKey(BLACKLIST_PREFIX + TEST_TOKEN)).thenReturn(false);

        // Act
        boolean result = tokenBlacklistService.isTokenBlacklisted(TEST_TOKEN);

        // Assert
        assertFalse(result);
        verify(redisTemplate).hasKey(BLACKLIST_PREFIX + TEST_TOKEN);
    }

    @Test
    void isTokenBlacklisted_WhenRedisReturnsNull_ShouldReturnFalse() {
        // Arrange
        when(redisTemplate.hasKey(BLACKLIST_PREFIX + TEST_TOKEN)).thenReturn(null);

        // Act
        boolean result = tokenBlacklistService.isTokenBlacklisted(TEST_TOKEN);

        // Assert
        assertFalse(result);
        verify(redisTemplate).hasKey(BLACKLIST_PREFIX + TEST_TOKEN);
    }
}