package com.colibro.controller.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        Long userId,
        Long roleId,
        String roleName
) {
}
