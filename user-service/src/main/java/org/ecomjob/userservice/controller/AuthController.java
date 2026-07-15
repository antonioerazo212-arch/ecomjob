package org.ecomjob.userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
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

/**
 * REST controller for user authentication operations.
 *
 * <p>Exposes endpoints to register users, authenticate credentials, refresh
 * access tokens and close active sessions.</p>
 */
@Tag(name = "Authentication", description = "Registration, login, token refresh and logout endpoints.")
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private AuthService authService;

    @Operation(
            summary = "Register a user",
            description = "Creates a new user account and assigns the requested roles.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "User data required for registration.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterRequest.class)
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Username, password or roles are missing.", content = @Content)
    })
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(
            summary = "Authenticate a user",
            description = "Validates username and password, then returns access and refresh tokens.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Credentials used to authenticate the user.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthRequest.class)
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Authentication completed successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Username or password is missing.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Credentials are invalid.", content = @Content)
    })
    @PostMapping("/authenticate")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @Operation(
            summary = "Refresh access token",
            description = "Rotates a valid refresh token and returns a new access token.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Refresh token associated with an active session.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RefreshTokenRequest.class)
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Token refreshed successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Refresh token is missing.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Refresh token is invalid or expired.", content = @Content)
    })
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @Operation(
            summary = "Logout",
            description = "Revokes the provided refresh token and, when a bearer token is supplied, blocklists the current access token.",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(
                    name = "X-Refresh-Token",
                    in = ParameterIn.HEADER,
                    required = false,
                    description = "Optional refresh token to revoke when it is not sent in the request body.",
                    schema = @Schema(type = "string")
            ),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = false,
                    description = "Optional refresh token to revoke.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LogoutRequest.class)
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Logout completed successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LogoutResponse.class)
                    )
            )
    })
    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(
            @Parameter(hidden = true) HttpServletRequest request,
            @RequestBody(required = false) LogoutRequest logoutRequest
    ) {
        return ResponseEntity.ok(authService.logout(request, logoutRequest));
    }
}
