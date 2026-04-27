package org.ecomjob.userservice.controller.dto;

import org.ecomjob.userservice.model.RoleName;

import java.util.Set;

public record RegisterRequest(
        String username,
        String password,
        Set<RoleName> roles
) {
}
