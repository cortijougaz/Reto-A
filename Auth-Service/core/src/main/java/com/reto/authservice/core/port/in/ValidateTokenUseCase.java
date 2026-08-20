package com.reto.authservice.core.port.in;

import com.reto.authservice.core.domain.AuthenticatedIdentity;
import reactor.core.publisher.Mono;

public interface ValidateTokenUseCase {

    Mono<AuthenticatedIdentity> validate(String token);
}
