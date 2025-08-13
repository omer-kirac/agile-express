package com.app.auth_server.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
@Service
public class TokenBlacklistService {

    private final RedisTemplate<String, String> redisTemplate;
    private final long jwtExpirationMs;
    private static final String TOKEN_BLACKLIST_PREFIX = "blacklist:";

    public TokenBlacklistService(RedisTemplate<String, String> redisTemplate,
                                 @Value("${jwt.expiration}") long jwtExpirationMs) {
        this.redisTemplate = redisTemplate;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public void blacklistToken(String token) {
        String key = buildKey(token);
        redisTemplate.opsForValue().set(key, "blacklisted", jwtExpirationMs, TimeUnit.MILLISECONDS);
    }

    public boolean isTokenBlacklisted(String token) {
        String key = buildKey(token);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private String buildKey(String token) {
        return TOKEN_BLACKLIST_PREFIX + token;
    }
}