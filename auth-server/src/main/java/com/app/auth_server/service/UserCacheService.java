package com.app.auth_server.service;

import com.app.auth_server.client.UserServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class UserCacheService {

    private final RedisTemplate<String, String> redisTemplate;
    private final UserServiceClient userServiceClient;

    private static final String USER_EMAIL_ID_PREFIX = "user:email:";
    private static final String USER_ID_EMAIL_PREFIX = "user:id:";
    private static final String USER_ROLE_PREFIX = "user:role:";
    private static final long CACHE_DURATION = 24; // 24 saat
    private static final TimeUnit CACHE_TIME_UNIT = TimeUnit.HOURS;

    public UserCacheService(RedisTemplate<String, String> redisTemplate,
                            UserServiceClient userServiceClient) {
        this.redisTemplate = redisTemplate;
        this.userServiceClient = userServiceClient;
    }

    public Long getUserIdByEmail(String email) {
        String cachedId = redisTemplate.opsForValue().get(buildEmailToIdKey(email));

        if (cachedId != null) {
            return Long.parseLong(cachedId);
        }

        Long userId = userServiceClient.getIdByEmail(email);
        if (userId != null) {
            setCacheValue(buildEmailToIdKey(email), userId.toString());
        }

        return userId;
    }

    public void invalidateUserCache(String email) {
        redisTemplate.delete(buildEmailToIdKey(email));
        redisTemplate.delete(buildRoleKey(email));
    }

    public String getUserRole(String email) {
        return redisTemplate.opsForValue().get(buildRoleKey(email));
    }

    public void setUserRole(String email, String role) {
        setCacheValue(buildRoleKey(email), role);
    }

    public void setUserIdEmailMapping(Long userId, String email) {
        // userId -> email mapping
        setCacheValue(buildIdToEmailKey(userId), email);

        // email -> userId mapping
        setCacheValue(buildEmailToIdKey(email), userId.toString());
    }

    // yardımcı methodlar
    private String buildEmailToIdKey(String email) {
        return USER_EMAIL_ID_PREFIX + email;
    }

    private String buildIdToEmailKey(Long userId) {
        return USER_ID_EMAIL_PREFIX + userId;
    }

    private String buildRoleKey(String email) {
        return USER_ROLE_PREFIX + email;
    }


    private void setCacheValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value, CACHE_DURATION, CACHE_TIME_UNIT);
    }
}