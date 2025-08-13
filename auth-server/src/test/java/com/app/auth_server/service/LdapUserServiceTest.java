package com.app.auth_server.service;

import com.app.auth_server.model.LdapUser;
import com.app.auth_server.model.UserRole;
import com.app.auth_server.repository.LdapUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LdapUserServiceTest {

    @Mock
    private LdapUserRepository ldapUserRepository;

    @Mock
    private LdapTemplate ldapTemplate;

    private LdapUserService ldapUserService;

    private LdapUser testUser;

    @BeforeEach
    void setUp() {
        ldapUserService = new LdapUserService(ldapUserRepository, ldapTemplate);
        
        testUser = new LdapUser();
        testUser.setUid("testuser");
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Arrange
        List<LdapUser> expectedUsers = Arrays.asList(testUser, new LdapUser());
        when(ldapUserRepository.findAll()).thenReturn(expectedUsers);

        // Act
        List<LdapUser> actualUsers = ldapUserService.getAllUsers();

        // Assert
        assertEquals(expectedUsers, actualUsers);
        verify(ldapUserRepository).findAll();
    }

    @Test
    void getUserByUid_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.singletonList(testUser));

        // Act
        LdapUser result = ldapUserService.getUserByUid("testuser");

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getUid(), result.getUid());
        verify(ldapTemplate).find(any(), eq(LdapUser.class));
    }

    @Test
    void getUserByUid_WhenUserDoesNotExist_ShouldReturnNull() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.emptyList());

        // Act
        LdapUser result = ldapUserService.getUserByUid("nonexistent");

        // Assert
        assertNull(result);
        verify(ldapTemplate).find(any(), eq(LdapUser.class));
    }

    @Test
    void getUserByEmail_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.singletonList(testUser));

        // Act
        LdapUser result = ldapUserService.getUserByEmail("test@example.com");

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(ldapTemplate).find(any(), eq(LdapUser.class));
    }

    @Test
    void getUserByEmail_WhenUserDoesNotExist_ShouldReturnNull() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.emptyList());

        // Act
        LdapUser result = ldapUserService.getUserByEmail("nonexistent@example.com");

        // Assert
        assertNull(result);
        verify(ldapTemplate).find(any(), eq(LdapUser.class));
    }

    @Test
    void updateUserRole_WhenUserExists_ShouldUpdateRole() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.singletonList(testUser));

        // Act
        LdapUser updatedUser = ldapUserService.updateUserRole("testuser", UserRole.ADMIN);

        // Assert
        assertNotNull(updatedUser);
        assertEquals(UserRole.ADMIN.name(), updatedUser.getRole());
        verify(ldapUserRepository).save(updatedUser);
    }

    @Test
    void updateUserRole_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(ResponseStatusException.class,
                () -> ldapUserService.updateUserRole("nonexistent", UserRole.ADMIN));
        verify(ldapUserRepository, never()).save(any());
    }

    @Test
    void updateUserRoleByEmail_WhenUserExists_ShouldUpdateRole() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.singletonList(testUser));

        // Act
        LdapUser updatedUser = ldapUserService.updateUserRoleByEmail("test@example.com", UserRole.ADMIN);

        // Assert
        assertNotNull(updatedUser);
        assertEquals(UserRole.ADMIN.name(), updatedUser.getRole());
        verify(ldapUserRepository).save(updatedUser);
    }

    @Test
    void updateUserRoleByEmail_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        when(ldapTemplate.find(any(), eq(LdapUser.class)))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(ResponseStatusException.class,
                () -> ldapUserService.updateUserRoleByEmail("nonexistent@example.com", UserRole.ADMIN));
        verify(ldapUserRepository, never()).save(any());
    }
}
