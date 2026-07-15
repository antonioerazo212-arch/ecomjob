package com.ecomjob.notificationworker.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    private Jws<Claims> parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
    }

    public String extractUsername(String token) {
        return parseToken(token).getBody().getSubject();
    }

    public List<String> extractRoles(String token) {
        Object rolesClaim = parseToken(token).getBody().get("roles");
        if (!(rolesClaim instanceof List<?> roles)) {
            return Collections.emptyList();
        }

        return roles.stream()
                .map(String::valueOf)
                .toList();
    }

    public List<String> extractScopes(String token) {
        Object scopeClaim = parseToken(token).getBody().get("scope");
        if (scopeClaim == null) {
            return Collections.emptyList();
        }

        if (scopeClaim instanceof String scopeString) {
            return List.of(scopeString.trim().split("\\s+")).stream()
                    .filter(value -> !value.isBlank())
                    .toList();
        }

        if (scopeClaim instanceof List<?> scopeList) {
            return scopeList.stream()
                    .map(String::valueOf)
                    .filter(value -> !value.isBlank())
                    .toList();
        }

        return Collections.emptyList();
    }

    public String extractTokenId(String token) {
        return parseToken(token).getBody().getId();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseToken(token).getBody();
            Date expiration = claims.getExpiration();
            String tokenIssuer = claims.getIssuer();
            String tokenAudience = claims.getAudience();

            return expiration != null
                    && expiration.after(new Date())
                    && issuer.equals(tokenIssuer)
                    && audience.equals(tokenAudience);
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}
