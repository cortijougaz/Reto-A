package com.reto.authservice.core.port.out;

import reactor.core.publisher.Mono;

public interface PasswordVerifierPort {

    Mono<Boolean> matches(String rawPassword, String encodedPassword);
}
