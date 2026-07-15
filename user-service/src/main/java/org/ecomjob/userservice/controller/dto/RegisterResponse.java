package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "User data returned after successful registration.")
public record RegisterResponse(
        @Schema(description = "Generated user identifier.", example = "42")
        Long id,

        @Schema(description = "Registered username.", example = "seller@example.com")
        String username,

        @Schema(description = "Roles assigned to the registered user.", example = "[\"ROLE_SELLER\"]")
        Set<String> roles
) {
}
