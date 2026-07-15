package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Access and refresh tokens returned after authentication or refresh.")
public record AuthResponse(
        @Schema(description = "JWT access token used as a bearer token.", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Refresh token used to obtain a new access token.", example = "8c4d1d3f-9e3c-4f2f-9c9c-3f8c2e1a1b22")
        String refreshToken,

        @Schema(description = "Token type expected by clients.", example = "Bearer", allowableValues = "Bearer")
        String tokenType,

        @Schema(description = "Access token lifetime in seconds.", example = "900")
        long expiresIn,

        @Schema(description = "Refresh token lifetime in seconds.", example = "1209600")
        long refreshExpiresIn
) {
}
