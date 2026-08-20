package com.reto.authservice.output.security;

import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.exception.InvalidTokenException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenAdapterTest {

    private static final Instant NOW = Instant.parse("2026-08-19T20:00:00Z");
    private static final String SECRET = encode("0123456789abcdef0123456789abcdef");

    @Test
    void shouldGenerateAndValidateToken() {
        JwtTokenAdapter adapter = adapter(SECRET, NOW);

        AccessToken token = adapter.generate(user());
        AuthenticatedIdentity identity = adapter.validate(token.value());

        assertEquals(user().id(), identity.userId());
        assertEquals("admin", identity.username());
        assertEquals(NOW, token.issuedAt());
        assertEquals(NOW.plusSeconds(900), token.expiresAt());
    }

    @Test
    void shouldRejectExpiredToken() {
        AccessToken token = adapter(SECRET, NOW).generate(user());
        JwtTokenAdapter validator = adapter(SECRET, NOW.plusSeconds(901));

        assertThrows(InvalidTokenException.class, () -> validator.validate(token.value()));
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {
        AccessToken token = adapter(SECRET, NOW).generate(user());
        String otherSecret = encode("abcdef0123456789abcdef0123456789");

        assertThrows(InvalidTokenException.class, () -> adapter(otherSecret, NOW).validate(token.value()));
    }

    private static JwtTokenAdapter adapter(String secret, Instant instant) {
        return new JwtTokenAdapter(
                new JwtProperties("auth-service", Duration.ofMinutes(15), secret),
                Clock.fixed(instant, ZoneOffset.UTC)
        );
    }

    private static User user() {
        return new User(
                UUID.fromString("7c5d8f72-b1a4-473f-a816-48fe7fc3ebfa"),
                "admin",
                "$2a$10$encodedPassword",
                true,
                NOW,
                NOW
        );
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
