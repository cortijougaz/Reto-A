package com.reto.authservice.core.business;

import com.reto.authservice.core.command.AuthenticateCommand;
import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.exception.InvalidCredentialsException;
import com.reto.authservice.core.port.out.PasswordVerifierPort;
import com.reto.authservice.core.port.out.TokenProviderPort;
import com.reto.authservice.core.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticateBusinessTest {

    private static final Instant NOW = Instant.parse("2026-08-19T20:00:00Z");

    @Mock
    private UserRepositoryPort userRepository;
    @Mock
    private PasswordVerifierPort passwordVerifier;
    @Mock
    private TokenProviderPort tokenProvider;

    private AuthenticateBusiness business;

    @BeforeEach
    void setUp() {
        business = new AuthenticateBusiness(userRepository, passwordVerifier, tokenProvider);
    }

    @Test
    void shouldGenerateTokenForValidCredentials() {
        User user = user(true);
        AccessToken token = new AccessToken("signed.jwt", NOW, NOW.plusSeconds(900));
        when(userRepository.findByUsername("admin")).thenReturn(Mono.just(user));
        when(passwordVerifier.matches("correct-password", user.passwordHash())).thenReturn(Mono.just(true));
        when(tokenProvider.generate(user)).thenReturn(token);

        StepVerifier.create(business.authenticate(new AuthenticateCommand("admin", "correct-password")))
                .expectNext(token)
                .verifyComplete();

        verify(tokenProvider).generate(user);
    }

    @Test
    void shouldRejectUnknownUserWithoutCheckingPassword() {
        when(userRepository.findByUsername("missing")).thenReturn(Mono.empty());

        StepVerifier.create(business.authenticate(new AuthenticateCommand("missing", "password")))
                .expectError(InvalidCredentialsException.class)
                .verify();

        verify(passwordVerifier, never()).matches(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
        verify(tokenProvider, never()).generate(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shouldRejectDisabledUser() {
        User user = user(false);
        when(userRepository.findByUsername("admin")).thenReturn(Mono.just(user));

        StepVerifier.create(business.authenticate(new AuthenticateCommand("admin", "password")))
                .expectError(InvalidCredentialsException.class)
                .verify();

        verify(passwordVerifier, never()).matches(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void shouldRejectInvalidPassword() {
        User user = user(true);
        when(userRepository.findByUsername("admin")).thenReturn(Mono.just(user));
        when(passwordVerifier.matches("wrong-password", user.passwordHash())).thenReturn(Mono.just(false));

        StepVerifier.create(business.authenticate(new AuthenticateCommand("admin", "wrong-password")))
                .expectError(InvalidCredentialsException.class)
                .verify();

        verify(tokenProvider, never()).generate(org.mockito.ArgumentMatchers.any());
    }

    private static User user(boolean enabled) {
        return new User(
                UUID.fromString("7c5d8f72-b1a4-473f-a816-48fe7fc3ebfa"),
                "admin",
                "$2a$10$encodedPassword",
                enabled,
                NOW,
                NOW
        );
    }

}
