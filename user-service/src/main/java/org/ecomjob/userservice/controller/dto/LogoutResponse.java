package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Logout operation result.")
public record LogoutResponse(
        @Schema(description = "Human-readable logout result.", example = "Logged out")
        String message
) {
}
