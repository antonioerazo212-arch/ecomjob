package org.ecomjob.userservice.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

@Service
public class AccessTokenBlocklistService {

    private static final String BLACKLIST_PREFIX = "auth:blacklist:jti:";
    private final StringRedisTemplate redisTemplate;

    public AccessTokenBlocklistService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void revoke(String tokenId, Date expiration) {
        if (tokenId == null || tokenId.isBlank() || expiration == null) {
            return;
        }

        long ttlMillis = expiration.getTime() - System.currentTimeMillis();
        if (ttlMillis <= 0) {
            return;
        }

        redisTemplate.opsForValue().set(BLACKLIST_PREFIX + tokenId, "1", Duration.ofMillis(ttlMillis));
    }

    public boolean isRevoked(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return false;
        }
        return redisTemplate.hasKey(BLACKLIST_PREFIX + tokenId);
    }
}
