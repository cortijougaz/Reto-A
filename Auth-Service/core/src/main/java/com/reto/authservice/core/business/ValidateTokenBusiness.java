package com.reto.authservice.core.business;

import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.exception.InvalidTokenException;
import com.reto.authservice.core.port.in.ValidateTokenUseCase;
import com.reto.authservice.core.port.out.TokenProviderPort;
import com.reto.authservice.core.port.out.UserRepositoryPort;
import com.reto.authservice.core.util.UseCaseService;
import reactor.core.publisher.Mono;

@UseCaseService
public class ValidateTokenBusiness implements ValidateTokenUseCase {

    private final TokenProviderPort tokenProvider;
    private final UserRepositoryPort userRepository;

    public ValidateTokenBusiness(TokenProviderPort tokenProvider, UserRepositoryPort userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    public Mono<AuthenticatedIdentity> validate(String token) {
        return Mono.fromCallable(() -> tokenProvider.validate(token))
                .flatMap(identity -> userRepository.findById(identity.userId())
                        .filter(User::enabled)
                        .filter(user -> user.username().equals(identity.username()))
                        .switchIfEmpty(Mono.error(InvalidTokenException::new))
                        .thenReturn(identity));
    }
}
