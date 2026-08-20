package com.reto.authservice.core.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    private static final Instant CREATED_AT = Instant.parse("2026-08-19T20:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-08-19T20:05:00Z");

    @Test
    void shouldCreateValidUserAndNormalizeUsername() {
        User user = new User(
                UUID.randomUUID(),
                "  alice  ",
                "$2a$10$encodedPassword",
                true,
                CREATED_AT,
                UPDATED_AT
        );

        assertEquals("alice", user.username());
        assertFalse(user.toString().contains(user.passwordHash()));
    }

    @Test
    void shouldRejectBlankUsername() {
        assertThrows(IllegalArgumentException.class, () -> new User(
                UUID.randomUUID(),
                "   ",
                "$2a$10$encodedPassword",
                true,
                CREATED_AT,
                UPDATED_AT
        ));
    }

    @Test
    void shouldRejectUpdateBeforeCreation() {
        assertThrows(IllegalArgumentException.class, () -> new User(
                UUID.randomUUID(),
                "alice",
                "$2a$10$encodedPassword",
                true,
                UPDATED_AT,
                CREATED_AT
        ));
    }
}
