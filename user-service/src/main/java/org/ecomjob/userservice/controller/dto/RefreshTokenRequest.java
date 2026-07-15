package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Refresh token payload used to rotate tokens.")
public record RefreshTokenRequest(
        @Schema(description = "Refresh token associated with an active session.", example = "8c4d1d3f-9e3c-4f2f-9c9c-3f8c2e1a1b22")
        String refreshToken
) {
}
