package com.reto.authservice.core.port.out;

import com.reto.authservice.core.domain.User;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserRepositoryPort {

    Mono<User> findByUsername(String username);

    Mono<User> findById(UUID id);
}
