package org.ecomjob.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    @Value("${jwt.access-token-validity-seconds:3600}")
    private long accessTokenValiditySeconds;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(UserDetails userDetails) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiration = new Date(now + (accessTokenValiditySeconds * 1000));
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        String scope = String.join(" ", toScopes(roles));

        Map<String, Object> claims = Map.of(
                "roles", roles,
                "scope", scope
        );

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuer(issuer)
                .setAudience(audience)
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(issuedAt)
                .setExpiration(expiration)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public long getTokenValiditySeconds() {
        return accessTokenValiditySeconds;
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return (List<String>) extractAllClaims(token).get("roles");
    }

    public List<String> extractScopes(String token) {
        Object scopeClaim = extractAllClaims(token).get("scope");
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
        return extractAllClaims(token).getId();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);
            String username = claims.getSubject();
            String tokenIssuer = claims.getIssuer();
            String tokenAudience = claims.getAudience();
            Date expiration = claims.getExpiration();

            return username != null
                    && username.equals(userDetails.getUsername())
                    && issuer.equals(tokenIssuer)
                    && audience.equals(tokenAudience)
                    && expiration != null
                    && expiration.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Set<String> toScopes(List<String> roles) {
        Set<String> scopes = new LinkedHashSet<>();
        for (String role : roles) {
            switch (role) {
                case "ROLE_ADMIN" -> {
                    scopes.add("auth:read");
                    scopes.add("auth:write");
                    scopes.add("notification:read");
                    scopes.add("notification:write");
                }
                case "ROLE_SELLER" -> {
                    scopes.add("auth:read");
                    scopes.add("notification:read");
                }
                case "ROLE_CUSTOMER" -> {
                    scopes.add("auth:read");
                    scopes.add("notification:read");
                }
                default -> {
                }
            }
        }
        return scopes;
    }

}
