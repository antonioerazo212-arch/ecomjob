package com.ecomjob.notificationworker.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AccessTokenBlocklistService {

    private static final String BLACKLIST_PREFIX = "auth:blacklist:jti:";

    private final StringRedisTemplate redisTemplate;

    public AccessTokenBlocklistService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isRevoked(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return false;
        }
        return redisTemplate.hasKey(BLACKLIST_PREFIX + tokenId);
    }
}
