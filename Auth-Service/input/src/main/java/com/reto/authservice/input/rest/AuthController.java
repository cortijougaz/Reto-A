package com.reto.authservice.input.rest;

import com.reto.authservice.core.port.in.AuthenticateUseCase;
import com.reto.authservice.core.port.in.ValidateTokenUseCase;
import com.reto.authservice.input.dto.TokenRequest;
import com.reto.authservice.input.dto.TokenResponse;
import com.reto.authservice.input.dto.TokenValidationResponse;
import com.reto.authservice.input.mapper.AuthApiMapper;
import com.reto.authservice.input.security.BearerTokenExtractor;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final AuthenticateUseCase authenticateUseCase;
    private final ValidateTokenUseCase validateTokenUseCase;
    private final AuthApiMapper mapper;
    private final BearerTokenExtractor bearerTokenExtractor;

    public AuthController(
            AuthenticateUseCase authenticateUseCase,
            ValidateTokenUseCase validateTokenUseCase,
            AuthApiMapper mapper,
            BearerTokenExtractor bearerTokenExtractor
    ) {
        this.authenticateUseCase = authenticateUseCase;
        this.validateTokenUseCase = validateTokenUseCase;
        this.mapper = mapper;
        this.bearerTokenExtractor = bearerTokenExtractor;
    }

    @PostMapping(path = "/token", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<TokenResponse> issueToken(@Valid @RequestBody TokenRequest request) {
        return authenticateUseCase.authenticate(mapper.toCommand(request))
                .map(mapper::toResponse);
    }

    @PostMapping("/validate")
    public Mono<TokenValidationResponse> validateToken(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        String token = bearerTokenExtractor.extract(authorizationHeader);
        return validateTokenUseCase.validate(token)
                .map(mapper::toResponse);
    }
}
