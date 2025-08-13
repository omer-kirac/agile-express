package com.app.auth_server.service;

import com.app.auth_server.model.JwtResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserCacheService userCacheService;

    public OAuth2SuccessHandler(JwtService jwtService, ObjectMapper objectMapper, UserCacheService userCacheService) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
        this.userCacheService = userCacheService;
    }

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();


        String email = oAuth2User.getAttribute("email");


        String userRole = userCacheService.getUserRole(email);

        if (userRole == null) {
            // varsayılan rol
            userRole = "TEAM_MEMBER";
            userCacheService.setUserRole(email, userRole);
        }

        // Redis'te kullanıcı ID'sini kontrol et jwt'ye eklemek için
        Long userId = userCacheService.getUserIdByEmail(email);


        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userRole);
        if (userId != null) {
            claims.put("userId", userId);
        }


        String token = jwtService.generateToken(email, claims);

//        // Token'ı console'a bastır test için
//        System.out.println("=== GOOGLE OAUTH2 TOKEN DEBUG ===");
//        System.out.println("Email: " + email);
//        System.out.println("Role: " + userRole);
//        System.out.println("UserId: " + userId);
//        System.out.println("JWT Token: " + token);
//        System.out.println("================================");




        // Secure HTTP-only cookie oluşturma
        jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie("jwt_token", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(86400);
        cookie.setDomain("localhost");


        String sameSite = "SameSite=Strict";
        response.setHeader("Set-Cookie", String.format("%s=%s; %s", cookie.getName(), cookie.getValue(), sameSite));
        

        response.addCookie(cookie);


        response.sendRedirect("http://localhost:5173/auth-callback?token=" + token);
    }
}