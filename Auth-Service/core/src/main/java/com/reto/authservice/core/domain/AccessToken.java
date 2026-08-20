package com.reto.authservice.core.domain;

import java.time.Instant;
import java.util.Objects;

public record AccessToken(String value, Instant issuedAt, Instant expiresAt) {

    public AccessToken {
        Objects.requireNonNull(value, "value is required");
        Objects.requireNonNull(issuedAt, "issuedAt is required");
        Objects.requireNonNull(expiresAt, "expiresAt is required");

        if (value.isBlank()) {
            throw new IllegalArgumentException("value cannot be blank");
        }
        if (!expiresAt.isAfter(issuedAt)) {
            throw new IllegalArgumentException("expiresAt must be after issuedAt");
        }
    }

    @Override
    public String toString() {
        return "AccessToken[value=<redacted>, issuedAt=" + issuedAt + ", expiresAt=" + expiresAt + ']';
    }
}
