package org.ecomjob.userservice.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.ecomjob.userservice.controller.dto.AuthRequest;
import org.ecomjob.userservice.controller.dto.AuthResponse;
import org.ecomjob.userservice.controller.dto.LogoutRequest;
import org.ecomjob.userservice.controller.dto.LogoutResponse;
import org.ecomjob.userservice.controller.dto.RefreshTokenRequest;
import org.ecomjob.userservice.controller.dto.RegisterRequest;
import org.ecomjob.userservice.controller.dto.RegisterResponse;
import org.ecomjob.userservice.model.Role;
import org.ecomjob.userservice.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;

@Service
@AllArgsConstructor
public class AuthService {

    private AuthenticationManager authManager;
    private UserService userService;
    private JwtUtil jwtUtil;
    private RefreshTokenService refreshTokenService;
    private AccessTokenBlocklistService accessTokenBlocklistService;

    public RegisterResponse register(RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username is required");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        }
        if (request.roles() == null || request.roles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "roles is required");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password());

        Set<Role> roles = new HashSet<>();
        request.roles().forEach(roleName -> roles.add(new Role(roleName)));
        user.setRoles(roles);

        User savedUser = userService.save(user);
        Set<String> roleNames = savedUser.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(java.util.stream.Collectors.toSet());

        return new RegisterResponse(savedUser.getId(), savedUser.getUsername(), roleNames);
    }

    public AuthResponse authenticate(AuthRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username is required");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password is required");
        }
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect username or password");
        }

        UserDetails userDetails = userService.loadUserByUsername(request.username());
        String accessToken = jwtUtil.generateToken(userDetails);
        RefreshTokenService.IssuedRefreshToken refreshToken = refreshTokenService.issueForUser(userDetails.getUsername());

        return new AuthResponse(
                accessToken,
                refreshToken.token(),
                "Bearer",
                jwtUtil.getTokenValiditySeconds(),
                refreshToken.expiresInSeconds()
        );
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        if (request == null || request.refreshToken() == null || request.refreshToken().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "refreshToken is required");
        }

        String username = refreshTokenService.getUsername(request.refreshToken())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        RefreshTokenService.IssuedRefreshToken rotated = refreshTokenService.rotate(request.refreshToken());
        if (rotated == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }

        UserDetails userDetails = userService.loadUserByUsername(username);
        String accessToken = jwtUtil.generateToken(userDetails);

        return new AuthResponse(
                accessToken,
                rotated.token(),
                "Bearer",
                jwtUtil.getTokenValiditySeconds(),
                rotated.expiresInSeconds()
        );
    }

    public LogoutResponse logout(HttpServletRequest request, LogoutRequest logoutRequest) {
        if (logoutRequest != null && logoutRequest.refreshToken() != null && !logoutRequest.refreshToken().isBlank()) {
            refreshTokenService.revoke(logoutRequest.refreshToken());
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);
            try {
                String tokenId = jwtUtil.extractTokenId(accessToken);
                accessTokenBlocklistService.revoke(tokenId, jwtUtil.extractExpiration(accessToken));
            } catch (Exception ignored) {
            }
        }

        String refreshHeader = request.getHeader("X-Refresh-Token");
        if (refreshHeader != null && !refreshHeader.isBlank()) {
            refreshTokenService.revoke(refreshHeader);
        }

        return new LogoutResponse("Logged out");
    }
}
