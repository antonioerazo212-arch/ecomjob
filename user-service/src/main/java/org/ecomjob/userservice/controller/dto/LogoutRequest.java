package org.ecomjob.userservice.controller.dto;

public record LogoutRequest(
        String refreshToken
) {
}
