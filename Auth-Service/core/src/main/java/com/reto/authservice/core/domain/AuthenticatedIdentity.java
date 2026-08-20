package com.reto.authservice.core.domain;

import java.util.Objects;
import java.util.UUID;

public record AuthenticatedIdentity(UUID userId, String username) {

    public AuthenticatedIdentity {
        Objects.requireNonNull(userId, "userId is required");
        Objects.requireNonNull(username, "username is required");
        username = username.trim();
        if (username.isEmpty()) {
            throw new IllegalArgumentException("username cannot be blank");
        }
    }
}
