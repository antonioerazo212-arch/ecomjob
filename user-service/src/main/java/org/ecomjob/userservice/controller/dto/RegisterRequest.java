package org.ecomjob.userservice.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.ecomjob.userservice.model.RoleName;

import java.util.Set;

@Schema(description = "User registration payload.")
public record RegisterRequest(
        @Schema(description = "Username for the new account.", example = "seller@example.com")
        String username,

        @Schema(
                description = "Plain text password for the new account.",
                example = "S3cr3tPass!",
                format = "password",
                accessMode = Schema.AccessMode.WRITE_ONLY
        )
        String password,

        @Schema(
                description = "Roles to assign to the new user.",
                example = "[\"ROLE_SELLER\"]",
                allowableValues = {"ROLE_CUSTOMER", "ROLE_SELLER", "ROLE_ADMIN"}
        )
        Set<RoleName> roles
) {
}
