package com.reqwriteai.dto.auth;

import com.reqwriteai.entity.User;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        String email,
        String fullName,
        String role) {
    public static AuthResponse of(String accessToken, String refreshToken, User user) {
        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                user.getEmail(),
                user.getFullName(),
                user.getRole().name());
    }
}
