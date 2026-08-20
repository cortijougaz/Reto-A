package com.reto.authservice.input.dto;

import java.time.Instant;

public record TokenResponse(
        String accessToken,
        String tokenType,
        Instant issuedAt,
        Instant expiresAt
) {
}
