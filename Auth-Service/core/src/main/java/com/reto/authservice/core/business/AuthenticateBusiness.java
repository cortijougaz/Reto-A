package com.reto.authservice.core.business;

import com.reto.authservice.core.command.AuthenticateCommand;
import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.exception.InvalidCredentialsException;
import com.reto.authservice.core.port.in.AuthenticateUseCase;
import com.reto.authservice.core.port.out.PasswordVerifierPort;
import com.reto.authservice.core.port.out.TokenProviderPort;
import com.reto.authservice.core.port.out.UserRepositoryPort;
import com.reto.authservice.core.util.UseCaseService;
import reactor.core.publisher.Mono;

@UseCaseService
public class AuthenticateBusiness implements AuthenticateUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordVerifierPort passwordVerifier;
    private final TokenProviderPort tokenProvider;

    public AuthenticateBusiness(
            UserRepositoryPort userRepository,
            PasswordVerifierPort passwordVerifier,
            TokenProviderPort tokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordVerifier = passwordVerifier;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public Mono<AccessToken> authenticate(AuthenticateCommand command) {
        return userRepository.findByUsername(command.username().trim())
                .filter(User::enabled)
                .flatMap(user -> passwordVerifier.matches(command.password(), user.passwordHash())
                        .filter(Boolean::booleanValue)
                        .map(passwordMatches -> user))
                .map(tokenProvider::generate)
                .switchIfEmpty(Mono.error(InvalidCredentialsException::new));
    }
}
