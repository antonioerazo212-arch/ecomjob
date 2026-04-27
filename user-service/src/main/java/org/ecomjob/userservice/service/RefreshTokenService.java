package org.ecomjob.userservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private static final String REFRESH_TOKEN_PREFIX = "auth:refresh:token:";
    private static final String REFRESH_USER_PREFIX = "auth:refresh:user:";

    private final StringRedisTemplate redisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long refreshTokenValiditySeconds;

    public RefreshTokenService(
            StringRedisTemplate redisTemplate,
            @Value("${jwt.refresh-token-validity-seconds:1209600}") long refreshTokenValiditySeconds
    ) {
        this.redisTemplate = redisTemplate;
        this.refreshTokenValiditySeconds = refreshTokenValiditySeconds;
    }

    public IssuedRefreshToken issueForUser(String username) {
        String userKey = REFRESH_USER_PREFIX + username;
        String previousToken = redisTemplate.opsForValue().get(userKey);
        if (previousToken != null && !previousToken.isBlank()) {
            redisTemplate.delete(REFRESH_TOKEN_PREFIX + previousToken);
        }

        String refreshToken = generateToken();
        Duration ttl = Duration.ofSeconds(refreshTokenValiditySeconds);
        redisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + refreshToken, username, ttl);
        redisTemplate.opsForValue().set(userKey, refreshToken, ttl);

        return new IssuedRefreshToken(refreshToken, refreshTokenValiditySeconds);
    }

    public Optional<String> getUsername(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + refreshToken));
    }

    public IssuedRefreshToken rotate(String refreshToken) {
        String username = getUsername(refreshToken).orElse(null);
        if (username == null) {
            return null;
        }
        revoke(refreshToken);
        return issueForUser(username);
    }

    public void revoke(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        String tokenKey = REFRESH_TOKEN_PREFIX + refreshToken;
        String username = redisTemplate.opsForValue().get(tokenKey);
        redisTemplate.delete(tokenKey);
        if (username != null && !username.isBlank()) {
            redisTemplate.delete(REFRESH_USER_PREFIX + username);
        }
    }

    private String generateToken() {
        byte[] buffer = new byte[48];
        secureRandom.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }

    public record IssuedRefreshToken(String token, long expiresInSeconds) {
    }
}
