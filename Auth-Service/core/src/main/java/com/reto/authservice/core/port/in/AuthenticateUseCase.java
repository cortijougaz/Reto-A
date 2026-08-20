package com.reto.authservice.core.port.in;

import com.reto.authservice.core.command.AuthenticateCommand;
import com.reto.authservice.core.domain.AccessToken;
import reactor.core.publisher.Mono;

public interface AuthenticateUseCase {

    Mono<AccessToken> authenticate(AuthenticateCommand command);
}
