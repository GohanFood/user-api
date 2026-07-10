package com.delivery.user.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record AuthResponse(
        String token,
        @JsonProperty("expires_in") long expiresIn,
        @JsonProperty("last_login_at") LocalDateTime lastLoginAt,
        AuthUser user
) {
    public record AuthUser(Long id, String name, String email) {
    }
}
