package com.app.auth_server.service;

import com.app.auth_server.model.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserCacheService userCacheService;

    public CustomUserDetailsService(UserCacheService userCacheService) {
        this.userCacheService = userCacheService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        String role = userCacheService.getUserRole(email);
        
        if (role == null) {

            role = "TEAM_MEMBER";
        }

        return new CustomUserDetails(email, role);
    }
}