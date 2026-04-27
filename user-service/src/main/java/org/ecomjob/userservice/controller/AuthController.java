package org.ecomjob.userservice.controller;

import lombok.AllArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import org.ecomjob.userservice.controller.dto.AuthRequest;
import org.ecomjob.userservice.controller.dto.AuthResponse;
import org.ecomjob.userservice.controller.dto.LogoutRequest;
import org.ecomjob.userservice.controller.dto.LogoutResponse;
import org.ecomjob.userservice.controller.dto.RefreshTokenRequest;
import org.ecomjob.userservice.controller.dto.RegisterRequest;
import org.ecomjob.userservice.controller.dto.RegisterResponse;
import org.ecomjob.userservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/authenticate")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(
            HttpServletRequest request,
            @RequestBody(required = false) LogoutRequest logoutRequest
    ) {
        return ResponseEntity.ok(authService.logout(request, logoutRequest));
    }
}
