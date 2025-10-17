package com.app.auth_server.controller;

import com.app.auth_server.client.UserServiceClient;
import com.app.auth_server.model.*;
import com.app.auth_server.service.JwtService;
import com.app.auth_server.service.LdapAuthenticationService;
import com.app.auth_server.service.LdapUserService;
import com.app.auth_server.service.TokenBlacklistService;
import com.app.auth_server.service.UserCacheService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Slf4j
public class AuthController {

    public AuthController(LdapAuthenticationService ldapAuthService,
                          LdapUserService ldapUserService,
                          JwtService jwtService,
                          UserServiceClient userServiceClient,
                          TokenBlacklistService tokenBlacklistService,
                          UserCacheService userCacheService) {
        this.ldapAuthService = ldapAuthService;
        this.ldapUserService = ldapUserService;
        this.jwtService = jwtService;
        this.userServiceClient = userServiceClient;
        this.tokenBlacklistService = tokenBlacklistService;
        this.userCacheService = userCacheService;
    }

    private final LdapAuthenticationService ldapAuthService;
    private final LdapUserService ldapUserService;
    private final JwtService jwtService;
    private final UserServiceClient userServiceClient;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserCacheService userCacheService;

    @PostMapping("/update-role")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Map<String, String>> updateUserRole(@RequestBody UpdateRoleRequest request) {
        Map<String, String> response = new HashMap<>();
        String email = request.getEmail();
        UserRole role = request.getRole();

        if (email == null || email.isEmpty() || role == null) {
            response.put("message", "Email ve rol bilgisi gereklidir");
            return ResponseEntity.badRequest().body(response);
        }


        if (email.toLowerCase().contains("@gmail.com")) {

            // Google kullanıcılarının LDAP'ta kaydı yok, o yüzden direkt Redis'e yazıyoruz
            userCacheService.setUserRole(email, role.toString());
            response.put("message", "Kullanıcı rolü başarıyla güncellendi");
            return ResponseEntity.ok(response);
        } else {

            LdapUser ldapUser = ldapUserService.getUserByEmail(email);
            if (ldapUser == null) {
                response.put("message", "Kullanıcı bulunamadı");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            ldapUserService.updateUserRoleByEmail(email, role);
            response.put("message", "Kullanıcı rolü başarıyla güncellendi");
            return ResponseEntity.ok(response);
        }
    }



    @PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest loginRequest) {
        String uid = loginRequest.getUid();
        String password = loginRequest.getPassword();

        Map<String, String> response = new HashMap<>();

        boolean authenticated = ldapAuthService.authenticate(uid, password);
        if (!authenticated) {
            response.put("message", "Giriş başarısız");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }


        LdapUser ldapUser = ldapUserService.getUserByUid(uid);
        if (ldapUser == null) {
            response.put("message", "Kullanıcı bulunamadı");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }


        Long userId = userCacheService.getUserIdByEmail(ldapUser.getEmail());
        if (userId == null) {
            response.put("message", "Kullanıcı ID'si bulunamadı");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }


        userCacheService.setUserIdEmailMapping(userId, ldapUser.getEmail());


        Map<String, Object> claims = new HashMap<>();
        claims.put("role", ldapUser.getRole());
        claims.put("userId", userId);
        
        String token = jwtService.generateToken(uid, claims);
        String refreshToken = jwtService.generateRefreshToken(uid, claims);
        
        response.put("token", token);
        response.put("refreshToken", refreshToken);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyToken(@RequestBody TokenRequest tokenRequest) {
        Map<String, Object> response = new HashMap<>();
        
        String token = tokenRequest.getToken();
        if (token == null || token.isEmpty()) {
            response.put("valid", false);
            response.put("message", "Token bulunamadı");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        boolean isValid = jwtService.validateToken(token);

        if (!isValid) {
            response.put("valid", false);
            response.put("message", "Geçersiz veya süresi dolmuş token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Claims claims = jwtService.getClaimsFromToken(token);
        response.put("valid", true);
        response.put("userId", claims.get("userId"));
        response.put("uid", claims.getSubject());
        response.put("role", claims.get("role"));
        response.put("expiresAt", claims.getExpiration());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(@RequestBody TokenRequest tokenRequest) {
        Map<String, String> response = new HashMap<>();

        String refreshToken = tokenRequest.getToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            response.put("message", "Refresh token bulunamadı");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        
        if (!jwtService.validateToken(refreshToken)) {
            response.put("message", "Geçersiz veya süresi dolmuş refresh token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Claims claims = jwtService.getClaimsFromToken(refreshToken);
        String uid = claims.getSubject();
        

        Map<String, Object> newClaims = new HashMap<>();
        newClaims.put("role", claims.get("role"));
        newClaims.put("userId", claims.get("userId"));


        String newToken = jwtService.generateToken(uid, newClaims);
        response.put("token", newToken);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody TokenRequest tokenRequest) {
        Map<String, String> response = new HashMap<>();
        
        String token = tokenRequest.getToken();
        if (token == null || token.isEmpty()) {
            response.put("message", "Token bulunamadı");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }


        tokenBlacklistService.blacklistToken(token);
        

        jwtService.invalidateToken(token);
        
        response.put("message", "Başarıyla çıkış yapıldı");
        return ResponseEntity.ok(response);
    }
}
