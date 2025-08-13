package com.app.auth_server.service;

import com.app.auth_server.client.UserServiceClient;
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
class UserCacheServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private UserCacheService userCacheService;

    private static final String TEST_EMAIL = "test@example.com";
    private static final Long TEST_USER_ID = 123L;
    private static final String TEST_ROLE = "USER";

    @BeforeEach
    void setUp() {
        userCacheService = new UserCacheService(redisTemplate, userServiceClient);
    }

    @Test
    void getUserIdByEmail_WhenCached_ShouldReturnCachedValue() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:email:" + TEST_EMAIL)).thenReturn(TEST_USER_ID.toString());

        // Act
        Long result = userCacheService.getUserIdByEmail(TEST_EMAIL);

        // Assert
        assertEquals(TEST_USER_ID, result);
        verify(userServiceClient, never()).getIdByEmail(any());
    }

    @Test
    void getUserIdByEmail_WhenNotCached_ShouldFetchAndCache() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:email:" + TEST_EMAIL)).thenReturn(null);
        when(userServiceClient.getIdByEmail(TEST_EMAIL)).thenReturn(TEST_USER_ID);

        // Act
        Long result = userCacheService.getUserIdByEmail(TEST_EMAIL);

        // Assert
        assertEquals(TEST_USER_ID, result);
        verify(userServiceClient).getIdByEmail(TEST_EMAIL);
        verify(valueOperations).set(
            eq("user:email:" + TEST_EMAIL),
            eq(TEST_USER_ID.toString()),
            eq(24L),
            eq(TimeUnit.HOURS)
        );
    }

    @Test
    void invalidateUserCache_ShouldDeleteBothKeys() {
        // Act
        userCacheService.invalidateUserCache(TEST_EMAIL);

        // Assert
        verify(redisTemplate).delete("user:email:" + TEST_EMAIL);
        verify(redisTemplate).delete("user:role:" + TEST_EMAIL);
    }

    @Test
    void getUserRole_ShouldReturnCachedRole() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:role:" + TEST_EMAIL)).thenReturn(TEST_ROLE);

        // Act
        String result = userCacheService.getUserRole(TEST_EMAIL);

        // Assert
        assertEquals(TEST_ROLE, result);
    }

    @Test
    void setUserRole_ShouldCacheRole() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        userCacheService.setUserRole(TEST_EMAIL, TEST_ROLE);

        // Assert
        verify(valueOperations).set(
            eq("user:role:" + TEST_EMAIL),
            eq(TEST_ROLE),
            eq(24L),
            eq(TimeUnit.HOURS)
        );
    }

    @Test
    void setUserIdEmailMapping_ShouldCacheBothMappings() {
        // Arrange
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        userCacheService.setUserIdEmailMapping(TEST_USER_ID, TEST_EMAIL);

        // Assert
        verify(valueOperations).set(
            eq("user:id:" + TEST_USER_ID),
            eq(TEST_EMAIL),
            eq(24L),
            eq(TimeUnit.HOURS)
        );
        verify(valueOperations).set(
            eq("user:email:" + TEST_EMAIL),
            eq(TEST_USER_ID.toString()),
            eq(24L),
            eq(TimeUnit.HOURS)
        );
    }
}