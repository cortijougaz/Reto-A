package com.reto.authservice.input.rest;

import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.core.exception.InvalidCredentialsException;
import com.reto.authservice.core.port.in.AuthenticateUseCase;
import com.reto.authservice.core.port.in.ValidateTokenUseCase;
import com.reto.authservice.input.error.GlobalExceptionHandler;
import com.reto.authservice.input.mapper.AuthApiMapper;
import com.reto.authservice.input.security.BearerTokenExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticateUseCase authenticateUseCase;
    @Mock
    private ValidateTokenUseCase validateTokenUseCase;

    private WebTestClient webClient;

    @BeforeEach
    void setUp() {
        AuthApiMapper mapper = Mappers.getMapper(AuthApiMapper.class);
        AuthController controller = new AuthController(
                authenticateUseCase,
                validateTokenUseCase,
                mapper,
                new BearerTokenExtractor()
        );
        webClient = WebTestClient.bindToController(controller)
                .controllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldIssueTokenForValidRequest() {
        Instant issuedAt = Instant.parse("2026-08-19T20:00:00Z");
        AccessToken token = new AccessToken("signed.jwt", issuedAt, issuedAt.plusSeconds(900));
        when(authenticateUseCase.authenticate(any())).thenReturn(Mono.just(token));

        webClient.post()
                .uri("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"admin","password":"correct-password"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.accessToken").isEqualTo("signed.jwt")
                .jsonPath("$.tokenType").isEqualTo("Bearer")
                .jsonPath("$.expiresAt").isEqualTo("2026-08-19T20:15:00Z");
    }

    @Test
    void shouldRejectInvalidDtoBeforeBusiness() {
        webClient.post()
                .uri("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":" ","password":" "}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.username").isEqualTo("username is required")
                .jsonPath("$.errors.password").isEqualTo("password is required");

        verify(authenticateUseCase, never()).authenticate(any());
    }

    @Test
    void shouldReturnUnauthorizedForInvalidCredentials() {
        when(authenticateUseCase.authenticate(any())).thenReturn(Mono.error(new InvalidCredentialsException()));

        webClient.post()
                .uri("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"admin","password":"wrong-password"}
                        """)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Authentication failed");
    }

    @Test
    void shouldValidateBearerToken() {
        UUID userId = UUID.fromString("7c5d8f72-b1a4-473f-a816-48fe7fc3ebfa");
        when(validateTokenUseCase.validate("signed.jwt"))
                .thenReturn(Mono.just(new AuthenticatedIdentity(userId, "admin")));

        webClient.post()
                .uri("/auth/validate")
                .header("Authorization", "Bearer signed.jwt")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.active").isEqualTo(true)
                .jsonPath("$.subject").isEqualTo(userId.toString())
                .jsonPath("$.username").isEqualTo("admin");

        verify(validateTokenUseCase).validate("signed.jwt");
    }

    @Test
    void shouldRejectMissingBearerToken() {
        webClient.post()
                .uri("/auth/validate")
                .exchange()
                .expectStatus().isUnauthorized();

        verify(validateTokenUseCase, never()).validate(any());
    }
}
