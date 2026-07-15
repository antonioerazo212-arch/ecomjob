package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Optional refresh token payload used during logout.")
public record LogoutRequest(
        @Schema(description = "Refresh token to revoke.", example = "8c4d1d3f-9e3c-4f2f-9c9c-3f8c2e1a1b22")
        String refreshToken
) {
}
