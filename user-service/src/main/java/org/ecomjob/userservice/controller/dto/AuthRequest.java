package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credentials used to authenticate a user.")
public record AuthRequest(
        @Schema(description = "Username registered in the platform.", example = "seller@example.com")
        String username,

        @Schema(
                description = "Plain text password for the account.",
                example = "S3cr3tPass!",
                format = "password",
                accessMode = Schema.AccessMode.WRITE_ONLY
        )
        String password
) {
}
