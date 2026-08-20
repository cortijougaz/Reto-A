package com.reto.authservice.output.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import reactor.test.StepVerifier;

class PasswordEncoderAdapterTest {

    private final PasswordEncoderAdapter adapter = new PasswordEncoderAdapter();
    private final String encodedPassword = new BCryptPasswordEncoder().encode("test-password");

    @Test
    void shouldVerifyMatchingPassword() {
        StepVerifier.create(adapter.matches("test-password", encodedPassword))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldRejectDifferentPassword() {
        StepVerifier.create(adapter.matches("wrong-password", encodedPassword))
                .expectNext(false)
                .verifyComplete();
    }
}
