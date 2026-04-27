package org.ecomjob.userservice.controller.dto;

import java.util.Set;

public record RegisterResponse(
        Long id,
        String username,
        Set<String> roles
) {
}
