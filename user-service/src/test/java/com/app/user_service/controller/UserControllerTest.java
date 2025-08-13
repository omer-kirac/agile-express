package com.app.user_service.controller;

import com.app.user_service.enums.LoginType;
import com.app.user_service.enums.Role;
import com.app.user_service.model.User;
import com.app.user_service.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("test@example.com");
        testUser.setRole(Role.ADMIN);
        testUser.setLoginType(LoginType.GOOGLE);
    }

    @Test
    void createUser_ShouldReturnCreatedUser() {
        when(userService.createUser(any(User.class))).thenReturn(testUser);

        User result = userController.createUser(testUser);

        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userService, times(1)).createUser(any(User.class));
    }

    @Test
    void getUserById_ShouldReturnUser() {
        when(userService.getUserById(1L)).thenReturn(testUser);

        User result = userController.getUserById(1L);

        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        verify(userService, times(1)).getUserById(1L);
    }

    @Test
    void getAllUsers_ShouldReturnListOfUsers() {
        List<User> users = Arrays.asList(testUser);
        when(userService.getAllUsers()).thenReturn(users);

        List<User> result = userController.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userService, times(1)).getAllUsers();
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() {
        User updatedUser = new User();
        updatedUser.setFirstName("Updated");
        updatedUser.setEmail("updated@example.com");

        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updatedUser);

        User result = userController.updateUser(1L, updatedUser);

        assertNotNull(result);
        assertEquals(updatedUser.getFirstName(), result.getFirstName());
        assertEquals(updatedUser.getEmail(), result.getEmail());
        verify(userService, times(1)).updateUser(eq(1L), any(User.class));
    }

    @Test
    void deleteUser_ShouldCallServiceDelete() {
        doNothing().when(userService).deleteUser(1L);

        userController.deleteUser(1L);

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void getUserByEmail_ShouldReturnUser() {
        when(userService.getUserByEmail("test@example.com")).thenReturn(testUser);

        User result = userController.getUserByEmail("test@example.com");

        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userService, times(1)).getUserByEmail("test@example.com");
    }

    @Test
    void getIdByEmail_ShouldReturnUserId() {
        when(userService.getIdByEmail("test@example.com")).thenReturn(1L);

        Long result = userController.getIdByEmail("test@example.com");

        assertEquals(1L, result);
        verify(userService, times(1)).getIdByEmail("test@example.com");
    }
}
