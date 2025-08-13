package com.app.auth_server.service;

import com.app.auth_server.model.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserCacheService userCacheService;

    private CustomUserDetailsService userDetailsService;

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_ROLE = "ADMIN";

    @BeforeEach
    void setUp() {
        userDetailsService = new CustomUserDetailsService(userCacheService);
    }

    @Test
    void loadUserByUsername_WhenRoleExists_ShouldReturnUserDetailsWithCachedRole() {
        // Arrange
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(TEST_ROLE);

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_EMAIL);

        // Assert
        assertNotNull(userDetails);
        assertTrue(userDetails instanceof CustomUserDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + TEST_ROLE)));
        verify(userCacheService).getUserRole(TEST_EMAIL);
    }

    @Test
    void loadUserByUsername_WhenRoleDoesNotExist_ShouldReturnUserDetailsWithDefaultRole() {
        // Arrange
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(null);

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_EMAIL);

        // Assert
        assertNotNull(userDetails);
        assertTrue(userDetails instanceof CustomUserDetails);
        assertEquals(TEST_EMAIL, userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEAM_MEMBER")));
        verify(userCacheService).getUserRole(TEST_EMAIL);
    }

    @Test
    void loadUserByUsername_ShouldCreateNewCustomUserDetailsInstance() {
        // Arrange
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(TEST_ROLE);

        // Act
        UserDetails userDetails1 = userDetailsService.loadUserByUsername(TEST_EMAIL);
        UserDetails userDetails2 = userDetailsService.loadUserByUsername(TEST_EMAIL);

        // Assert
        assertNotNull(userDetails1);
        assertNotNull(userDetails2);
        assertNotSame(userDetails1, userDetails2, "Her çağrıda yeni bir instance oluşturulmalı");
    }
}
