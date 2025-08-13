package com.app.auth_server.service;

import com.app.auth_server.model.JwtResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OAuth2SuccessHandlerTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private UserCacheService userCacheService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @Mock
    private OAuth2User oAuth2User;

    private OAuth2SuccessHandler oAuth2SuccessHandler;

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_ROLE = "TEAM_MEMBER";
    private static final Long TEST_USER_ID = 123L;
    private static final String TEST_TOKEN = "test.jwt.token";

    @BeforeEach
    void setUp() {
        oAuth2SuccessHandler = new OAuth2SuccessHandler(jwtService, objectMapper, userCacheService);
    }

    @Test
    void onAuthenticationSuccess_WithExistingRole_ShouldGenerateTokenAndRedirect() throws IOException {
        // Arrange
        setupCommonMocks();
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(TEST_ROLE);
        when(userCacheService.getUserIdByEmail(TEST_EMAIL)).thenReturn(TEST_USER_ID);
        
        Map<String, Object> expectedClaims = new HashMap<>();
        expectedClaims.put("role", TEST_ROLE);
        expectedClaims.put("userId", TEST_USER_ID);
        when(jwtService.generateToken(eq(TEST_EMAIL), argThat(claims -> 
            claims.get("role").equals(TEST_ROLE) && 
            claims.get("userId").equals(TEST_USER_ID)
        ))).thenReturn(TEST_TOKEN);

        // Act
        oAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(userCacheService, never()).setUserRole(any(), any());
        verify(jwtService).generateToken(eq(TEST_EMAIL), any());
        verify(response).addCookie(any());
        verify(response).setHeader(eq("Set-Cookie"), contains("SameSite=Strict"));
        verify(response).sendRedirect(contains("/auth-callback?token=" + TEST_TOKEN));
    }

    @Test
    void onAuthenticationSuccess_WithoutExistingRole_ShouldSetDefaultRoleAndGenerateToken() throws IOException {
        // Arrange
        setupCommonMocks();
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(null);
        when(userCacheService.getUserIdByEmail(TEST_EMAIL)).thenReturn(TEST_USER_ID);
        when(jwtService.generateToken(eq(TEST_EMAIL), any())).thenReturn(TEST_TOKEN);

        // Act
        oAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(userCacheService).setUserRole(TEST_EMAIL, TEST_ROLE);
        verify(jwtService).generateToken(eq(TEST_EMAIL), any());
        verify(response).addCookie(any());
        verify(response).setHeader(eq("Set-Cookie"), contains("SameSite=Strict"));
        verify(response).sendRedirect(contains("/auth-callback?token=" + TEST_TOKEN));
    }

    @Test
    void onAuthenticationSuccess_WithoutUserId_ShouldGenerateTokenWithoutUserId() throws IOException {
        // Arrange
        setupCommonMocks();
        when(userCacheService.getUserRole(TEST_EMAIL)).thenReturn(TEST_ROLE);
        when(userCacheService.getUserIdByEmail(TEST_EMAIL)).thenReturn(null);
        when(jwtService.generateToken(eq(TEST_EMAIL), argThat(claims -> 
            claims.get("role").equals(TEST_ROLE) && 
            !claims.containsKey("userId")
        ))).thenReturn(TEST_TOKEN);

        // Act
        oAuth2SuccessHandler.onAuthenticationSuccess(request, response, authentication);

        // Assert
        verify(jwtService).generateToken(eq(TEST_EMAIL), argThat(claims -> 
            !claims.containsKey("userId")));
        verify(response).addCookie(any());
        verify(response).sendRedirect(contains("/auth-callback?token=" + TEST_TOKEN));
    }

    private void setupCommonMocks() {
        when(authentication.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(TEST_EMAIL);
    }
}
