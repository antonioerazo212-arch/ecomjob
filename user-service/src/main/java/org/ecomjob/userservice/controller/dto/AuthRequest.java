package org.ecomjob.userservice.controller.dto;

public record AuthRequest(
        String username,
        String password
) {
}
