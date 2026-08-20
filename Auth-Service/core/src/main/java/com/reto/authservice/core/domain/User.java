package com.reto.authservice.core.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record User(
        UUID id,
        String username,
        String passwordHash,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {

    public User {
        Objects.requireNonNull(id, "id is required");
        username = requireText(username, "username");
        passwordHash = requireText(passwordHash, "passwordHash");
        Objects.requireNonNull(createdAt, "createdAt is required");
        Objects.requireNonNull(updatedAt, "updatedAt is required");

        if (username.length() > 100) {
            throw new IllegalArgumentException("username cannot exceed 100 characters");
        }
        if (passwordHash.length() > 255) {
            throw new IllegalArgumentException("passwordHash cannot exceed 255 characters");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt cannot be before createdAt");
        }
    }

    @Override
    public String toString() {
        return "User[id=" + id
                + ", username=" + username
                + ", passwordHash=<redacted>"
                + ", enabled=" + enabled
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt + ']';
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalizedValue = value.trim();
        if (normalizedValue.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return normalizedValue;
    }
}
